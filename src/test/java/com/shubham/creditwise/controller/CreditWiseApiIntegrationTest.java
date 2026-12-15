package com.shubham.creditwise.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** End-to-end API test: register, log in with JWT, score applicants, read history and model info. */
@SpringBootTest
@AutoConfigureMockMvc
class CreditWiseApiIntegrationTest {

    private static final String RISKY_APPLICANT = """
            {"age":25,"annualIncome":300000,"loanAmount":400000,"loanTermMonths":60,"creditScore":560,
             "debtToIncome":0.55,"employmentYears":1,"numOpenLoans":4,"pastDelinquencies":3}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void fullPredictionFlowWithJwt() throws Exception {
        String token = registerAndGetToken();

        mockMvc.perform(post("/api/predictions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(RISKY_APPLICANT))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.riskBand").value("HIGH"))
                .andExpect(jsonPath("$.decision").value("REJECT"))
                .andExpect(jsonPath("$.defaultProbability", greaterThan(0.5)))
                .andExpect(jsonPath("$.topFactors", hasSize(3)))
                .andExpect(jsonPath("$.topFactors[0].feature").value("credit_score"));

        mockMvc.perform(get("/api/predictions").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));

        mockMvc.perform(get("/api/model").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.testMetrics.rocAuc", greaterThan(0.8)));
    }

    @Test
    void requestsWithoutTokenAreRejected() throws Exception {
        mockMvc.perform(post("/api/predictions").contentType(MediaType.APPLICATION_JSON).content(RISKY_APPLICANT))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void invalidApplicantDataIsRejected() throws Exception {
        String token = registerAndGetToken();
        String invalid = RISKY_APPLICANT.replace("\"creditScore\":560", "\"creditScore\":1200");

        mockMvc.perform(post("/api/predictions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalid))
                .andExpect(status().isBadRequest());
    }

    @Test
    void analystCannotOpenAdminStats() throws Exception {
        String token = registerAndGetToken();

        mockMvc.perform(get("/api/admin/stats").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void wrongPasswordGives401() throws Exception {
        String email = registerAndReturnEmail();

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"wrong-password\"}"))
                .andExpect(status().isUnauthorized());
    }

    private String registerAndGetToken() throws Exception {
        String email = registerAndReturnEmail();
        String body = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"Secret@123\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.accessToken");
    }

    private String registerAndReturnEmail() throws Exception {
        String email = "analyst-" + UUID.randomUUID() + "@test.com";
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Test Analyst\",\"email\":\"" + email + "\",\"password\":\"Secret@123\"}"))
                .andExpect(status().isCreated());
        return email;
    }
}

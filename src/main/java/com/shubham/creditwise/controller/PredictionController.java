package com.shubham.creditwise.controller;

import com.shubham.creditwise.dto.LoanApplicationRequest;
import com.shubham.creditwise.dto.ModelInfoResponse;
import com.shubham.creditwise.dto.PageResponse;
import com.shubham.creditwise.dto.PredictionResponse;
import com.shubham.creditwise.service.PredictionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@Tag(name = "Predictions", description = "Score loan applicants and explain the result")
@SecurityRequirement(name = "bearerAuth")
public class PredictionController {

    private final PredictionService predictionService;

    public PredictionController(PredictionService predictionService) {
        this.predictionService = predictionService;
    }

    @PostMapping("/predictions")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Predict default risk for a loan applicant, with an explanation")
    public PredictionResponse predict(@Valid @RequestBody LoanApplicationRequest request, Authentication auth) {
        return predictionService.predict(request, auth.getName());
    }

    @GetMapping("/predictions")
    @Operation(summary = "My prediction history (newest first)")
    public PageResponse<PredictionResponse> history(@RequestParam(defaultValue = "0") int page,
                                                    @RequestParam(defaultValue = "20") int size,
                                                    Authentication auth) {
        return PageResponse.from(predictionService.history(auth.getName(), page, size));
    }

    @GetMapping("/predictions/{id}")
    @Operation(summary = "One prediction with its explanation")
    public PredictionResponse get(@PathVariable Long id, Authentication auth) {
        boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return predictionService.get(id, auth.getName(), isAdmin);
    }

    @GetMapping("/model")
    @Operation(summary = "Model details: algorithm, learned weights, threshold and test-set metrics")
    public ModelInfoResponse model() {
        return predictionService.modelInfo();
    }
}

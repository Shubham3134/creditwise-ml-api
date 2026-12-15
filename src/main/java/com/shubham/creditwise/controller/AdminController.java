package com.shubham.creditwise.controller;

import com.shubham.creditwise.dto.PortfolioStats;
import com.shubham.creditwise.service.PredictionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@Tag(name = "Admin", description = "Portfolio statistics (ADMIN role)")
@SecurityRequirement(name = "bearerAuth")
public class AdminController {

    private final PredictionService predictionService;

    public AdminController(PredictionService predictionService) {
        this.predictionService = predictionService;
    }

    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Counts by risk band and average default probability across all predictions")
    public PortfolioStats stats() {
        return predictionService.portfolioStats();
    }
}

package com.shubham.creditwise.service;

import com.shubham.creditwise.dto.LoanApplicationRequest;
import com.shubham.creditwise.dto.ModelInfoResponse;
import com.shubham.creditwise.dto.PortfolioStats;
import com.shubham.creditwise.dto.PredictionResponse;
import com.shubham.creditwise.dto.RiskFactor;
import com.shubham.creditwise.entity.LoanPrediction;
import com.shubham.creditwise.entity.RiskBand;
import com.shubham.creditwise.exception.ResourceNotFoundException;
import com.shubham.creditwise.ml.CreditRiskModel;
import com.shubham.creditwise.ml.FeatureContribution;
import com.shubham.creditwise.repository.LoanPredictionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class PredictionService {

    private static final int TOP_FACTORS = 3;

    private final CreditRiskModel model;
    private final ExplanationService explanationService;
    private final LoanPredictionRepository predictions;

    public PredictionService(CreditRiskModel model, ExplanationService explanationService,
                             LoanPredictionRepository predictions) {
        this.model = model;
        this.explanationService = explanationService;
        this.predictions = predictions;
    }

    /** Scores an applicant, explains the result and stores it for auditing. */
    @Transactional
    public PredictionResponse predict(LoanApplicationRequest request, String userEmail) {
        double[] features = toFeatureVector(request.toFeatureMap());
        double probability = Math.round(model.predictProbability(features) * 10_000) / 10_000.0;
        RiskBand band = bandFor(probability);
        List<FeatureContribution> top = model.explain(features).subList(0, TOP_FACTORS);
        String explanation = explanationService.explain(probability, band, top);

        LoanPrediction saved = predictions.save(new LoanPrediction(
                request.age(), request.annualIncome(), request.loanAmount(), request.loanTermMonths(),
                request.creditScore(), request.debtToIncome(), request.employmentYears(), request.numOpenLoans(),
                request.pastDelinquencies(), probability, band, explanation, userEmail));

        return PredictionResponse.from(saved, top.stream().map(RiskFactor::from).toList());
    }

    @Transactional(readOnly = true)
    public Page<PredictionResponse> history(String userEmail, int page, int size) {
        return predictions.findByCreatedByOrderByCreatedAtDesc(userEmail, PageRequest.of(page, Math.min(size, 100)))
                .map(p -> PredictionResponse.from(p, List.of()));
    }

    @Transactional(readOnly = true)
    public PredictionResponse get(Long id, String userEmail, boolean isAdmin) {
        LoanPrediction p = predictions.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prediction " + id + " not found"));
        if (!isAdmin && !p.getCreatedBy().equals(userEmail)) {
            throw new AccessDeniedException("Not your prediction");
        }
        double[] features = {p.getAge(), p.getAnnualIncome(), p.getLoanAmount(), p.getLoanTermMonths(),
                p.getCreditScore(), p.getDebtToIncome(), p.getEmploymentYears(), p.getNumOpenLoans(),
                p.getPastDelinquencies()};
        List<RiskFactor> top = model.explain(features).subList(0, TOP_FACTORS).stream().map(RiskFactor::from).toList();
        return PredictionResponse.from(p, top);
    }

    @Transactional(readOnly = true)
    public PortfolioStats portfolioStats() {
        Double avg = predictions.averageDefaultProbability();
        return new PortfolioStats(predictions.count(),
                predictions.countByRiskBand(RiskBand.LOW),
                predictions.countByRiskBand(RiskBand.MEDIUM),
                predictions.countByRiskBand(RiskBand.HIGH),
                avg == null ? 0 : Math.round(avg * 1000) / 1000.0);
    }

    public ModelInfoResponse modelInfo() {
        String[] names = model.featureNames();
        double[] weights = model.weights();
        Map<String, Double> byName = new LinkedHashMap<>();
        for (int i = 0; i < names.length; i++) {
            byName.put(names[i], Math.round(weights[i] * 1000) / 1000.0);
        }
        return new ModelInfoResponse("Logistic Regression (gradient descent, L2) with standard scaling",
                model.trainSize(), model.testSize(), model.threshold(), byName, model.testMetrics());
    }

    RiskBand bandFor(double probability) {
        double lowCutoff = Math.min(0.15, model.threshold() / 2);
        if (model.isHighRisk(probability)) {
            return RiskBand.HIGH;
        }
        return probability < lowCutoff ? RiskBand.LOW : RiskBand.MEDIUM;
    }

    /** Orders the request's values the same way as the model's training columns. */
    private double[] toFeatureVector(Map<String, Double> values) {
        String[] names = model.featureNames();
        double[] vector = new double[names.length];
        for (int i = 0; i < names.length; i++) {
            Double v = values.get(names[i]);
            if (v == null) {
                throw new IllegalStateException("Request is missing model feature " + names[i]);
            }
            vector[i] = v;
        }
        return vector;
    }
}

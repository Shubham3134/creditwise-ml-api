package com.shubham.creditwise.service;

import com.shubham.creditwise.entity.RiskBand;
import com.shubham.creditwise.ml.FeatureContribution;
import dev.langchain4j.model.chat.ChatLanguageModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Turns the model's top factors into a short explanation for a loan officer.
 * Uses an LLM when one is configured, otherwise (or on any LLM error) a deterministic template.
 */
@Service
public class ExplanationService {

    private static final Logger log = LoggerFactory.getLogger(ExplanationService.class);

    private static final String PROMPT = """
            You are a credit analyst assistant. Write 2 or 3 short sentences explaining this loan risk
            assessment to a bank loan officer in plain English. Use only the facts below, do not invent numbers,
            and do not mention any personal attributes other than those listed.

            Probability of default: %s
            Risk band: %s (recommended decision: %s)
            Main factors (positive = increases risk, negative = decreases risk):
            %s
            """;

    private final ObjectProvider<ChatLanguageModel> chatModelProvider;

    public ExplanationService(ObjectProvider<ChatLanguageModel> chatModelProvider) {
        this.chatModelProvider = chatModelProvider;
    }

    public String explain(double probability, RiskBand band, List<FeatureContribution> topFactors) {
        ChatLanguageModel llm = chatModelProvider.getIfAvailable();
        if (llm != null) {
            try {
                String factors = topFactors.stream()
                        .map(f -> "- " + f.feature() + " = " + format(f.value()) + " (effect " + f.contribution() + ")")
                        .collect(Collectors.joining("\n"));
                return llm.generate(PROMPT.formatted(percent(probability), band, band.decision(), factors)).trim();
            } catch (RuntimeException e) {
                log.warn("LLM explanation failed, using template instead: {}", e.getMessage());
            }
        }
        return templateExplanation(probability, band, topFactors);
    }

    static String templateExplanation(double probability, RiskBand band, List<FeatureContribution> topFactors) {
        String factors = topFactors.stream()
                .map(f -> readable(f.feature()) + " of " + format(f.value()) + " " + f.direction())
                .collect(Collectors.joining("; "));
        return "Estimated probability of default is " + percent(probability) + " (" + band + " risk, recommended: "
                + band.decision().replace('_', ' ').toLowerCase(Locale.ROOT) + "). Main factors: " + factors + ".";
    }

    private static String readable(String feature) {
        return feature.replace('_', ' ');
    }

    private static String percent(double p) {
        return String.format(Locale.ROOT, "%.1f%%", p * 100);
    }

    private static String format(double v) {
        return v == Math.rint(v) ? String.valueOf((long) v) : String.format(Locale.ROOT, "%.2f", v);
    }
}

package com.shubham.creditwise.config;

import com.shubham.creditwise.ml.CreditRiskModel;
import com.shubham.creditwise.ml.Dataset;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.io.InputStream;

/** Trains the credit-risk model once at startup from the bundled CSV dataset. */
@Configuration
public class ModelConfig {

    private static final Logger log = LoggerFactory.getLogger(ModelConfig.class);

    @Bean
    public CreditRiskModel creditRiskModel(@Value("${creditwise.model.data:classpath:data/credit_data.csv}") Resource data,
                                           @Value("${creditwise.model.seed:42}") long seed) throws IOException {
        long start = System.currentTimeMillis();
        try (InputStream in = data.getInputStream()) {
            Dataset dataset = Dataset.fromCsv(in, "default");
            CreditRiskModel model = CreditRiskModel.train(dataset, seed);
            log.info("Trained credit-risk model on {} rows in {} ms, threshold={}, test metrics={}",
                    dataset.size(), System.currentTimeMillis() - start, model.threshold(), model.testMetrics());
            return model;
        }
    }
}

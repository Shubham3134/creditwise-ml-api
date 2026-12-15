package com.shubham.creditwise;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * CreditWise: predicts the probability that a loan applicant will default and explains why.
 */
@SpringBootApplication
public class CreditWiseApplication {

    public static void main(String[] args) {
        SpringApplication.run(CreditWiseApplication.class, args);
    }
}

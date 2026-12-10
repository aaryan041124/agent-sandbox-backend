package com.example.insurance.service;

import com.example.insurance.model.Coverage;
import com.example.insurance.model.Plan;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Period;
import org.springframework.stereotype.Component;

/** Illustrative pricing only: base rate x amount x age x term x smoker loading. */
@Component
public class PremiumCalculator {

    public BigDecimal monthlyPremium(Plan plan, Coverage coverage, LocalDate dateOfBirth, LocalDate today) {
        int age = Period.between(dateOfBirth, today).getYears();
        BigDecimal thousands = BigDecimal.valueOf(coverage.coverageAmount()).divide(BigDecimal.valueOf(1000));
        return plan.ratePer1000()
                .multiply(thousands)
                .multiply(ageFactor(age))
                .multiply(termFactor(coverage.termYears()))
                .multiply(coverage.smoker() ? new BigDecimal("1.75") : BigDecimal.ONE)
                .setScale(2, RoundingMode.HALF_UP);
    }

    static BigDecimal ageFactor(int age) {
        if (age < 30) return new BigDecimal("1.0");
        if (age < 40) return new BigDecimal("1.2");
        if (age < 50) return new BigDecimal("1.8");
        if (age < 60) return new BigDecimal("3.0");
        return new BigDecimal("5.0");
    }

    static BigDecimal termFactor(int termYears) {
        if (termYears <= 10) return new BigDecimal("1.0");
        if (termYears <= 15) return new BigDecimal("1.1");
        if (termYears <= 20) return new BigDecimal("1.2");
        return new BigDecimal("1.45");
    }
}

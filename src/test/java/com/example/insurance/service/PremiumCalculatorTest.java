package com.example.insurance.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.insurance.model.Coverage;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class PremiumCalculatorTest {
    private final PremiumCalculator calc = new PremiumCalculator();
    private final PlanCatalog plans = new PlanCatalog();
    private final LocalDate today = LocalDate.of(2026, 1, 1);

    @Test
    void youngNonSmokerShortTerm() {
        var plan = plans.find("essential").orElseThrow();
        // 0.09 * 250 * 1.0 * 1.0 = 22.50
        var result = calc.monthlyPremium(plan, new Coverage("essential", 250_000, 10, false),
                LocalDate.of(2000, 6, 1), today);
        assertEquals(new BigDecimal("22.50"), result);
    }

    @Test
    void smokerAndOlderAgeCostMore() {
        var plan = plans.find("plus").orElseThrow();
        var base = calc.monthlyPremium(plan, new Coverage("plus", 250_000, 20, false), LocalDate.of(1990, 1, 1), today);
        var smoker = calc.monthlyPremium(plan, new Coverage("plus", 250_000, 20, true), LocalDate.of(1990, 1, 1), today);
        var older = calc.monthlyPremium(plan, new Coverage("plus", 250_000, 20, false), LocalDate.of(1970, 1, 1), today);
        assertTrue(smoker.compareTo(base) > 0);
        assertTrue(older.compareTo(base) > 0);
    }
}

package com.example.insurance.model;

import java.math.BigDecimal;
import java.util.List;

/** A purchasable plan. {@code ratePer1000} is the monthly base cost per $1,000 of cover. */
public record Plan(
        String id,
        String name,
        String description,
        BigDecimal ratePer1000,
        List<String> features) {
}

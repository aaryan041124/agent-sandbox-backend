package com.example.insurance.service;

import com.example.insurance.model.Plan;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class PlanCatalog {
    private final List<Plan> plans = List.of(
            new Plan("essential", "Essential",
                    "Straightforward term life protection at the lowest price.",
                    new BigDecimal("0.09"),
                    List.of("Death benefit", "Fixed premium for the whole term")),
            new Plan("plus", "Plus",
                    "Adds living benefits for serious illness.",
                    new BigDecimal("0.12"),
                    List.of("Death benefit", "Fixed premium for the whole term", "Critical illness advance")),
            new Plan("premier", "Premier",
                    "Our most complete cover, including waiver of premium.",
                    new BigDecimal("0.16"),
                    List.of("Death benefit", "Fixed premium for the whole term", "Critical illness advance",
                            "Waiver of premium on disability")));

    public List<Plan> all() { return plans; }

    public Optional<Plan> find(String id) {
        return plans.stream().filter(p -> p.id().equals(id)).findFirst();
    }
}

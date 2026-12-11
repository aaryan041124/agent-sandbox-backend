package com.example.insurance.controller;

import com.example.insurance.model.Plan;
import com.example.insurance.service.PlanCatalog;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/plans")
public class PlanController {
    private final PlanCatalog catalog;

    public PlanController(PlanCatalog catalog) {
        this.catalog = catalog;
    }

    @GetMapping
    public List<Plan> list() {
        return catalog.all();
    }
}

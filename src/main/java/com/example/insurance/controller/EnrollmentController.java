package com.example.insurance.controller;

import com.example.insurance.dto.BeneficiariesRequest;
import com.example.insurance.model.Coverage;
import com.example.insurance.model.Enrollment;
import com.example.insurance.model.PersonalInfo;
import com.example.insurance.service.EnrollmentService;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/enrollment")
public class EnrollmentController {
    private final EnrollmentService service;

    public EnrollmentController(EnrollmentService service) {
        this.service = service;
    }

    @GetMapping
    public Enrollment get(Principal user) {
        return service.get(user.getName());
    }

    @PutMapping("/personal-info")
    public Enrollment personalInfo(Principal user, @Valid @RequestBody PersonalInfo body) {
        return service.savePersonalInfo(user.getName(), body);
    }

    @PutMapping("/coverage")
    public Enrollment coverage(Principal user, @Valid @RequestBody Coverage body) {
        return service.saveCoverage(user.getName(), body);
    }

    @PutMapping("/beneficiaries")
    public Enrollment beneficiaries(Principal user, @Valid @RequestBody BeneficiariesRequest body) {
        return service.saveBeneficiaries(user.getName(), body.beneficiaries());
    }

    @PostMapping("/submit")
    public Enrollment submit(Principal user) {
        return service.submit(user.getName());
    }
}

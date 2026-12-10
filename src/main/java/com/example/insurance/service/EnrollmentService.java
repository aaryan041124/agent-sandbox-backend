package com.example.insurance.service;

import com.example.insurance.model.Beneficiary;
import com.example.insurance.model.Coverage;
import com.example.insurance.model.Enrollment;
import com.example.insurance.model.EnrollmentStatus;
import com.example.insurance.model.PersonalInfo;
import com.example.insurance.model.Plan;
import com.example.insurance.repository.EnrollmentRepository;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class EnrollmentService {
    static final int MIN_AGE = 18;
    static final int MAX_AGE = 70;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final EnrollmentRepository repository;
    private final PlanCatalog plans;
    private final PremiumCalculator calculator;

    public EnrollmentService(EnrollmentRepository repository, PlanCatalog plans, PremiumCalculator calculator) {
        this.repository = repository;
        this.plans = plans;
        this.calculator = calculator;
    }

    /** Returns the user's enrolment, or an empty draft (not persisted) if they haven't started. */
    public Enrollment get(String email) {
        return repository.findByUserEmail(email).orElseGet(() -> new Enrollment(email));
    }

    public Enrollment savePersonalInfo(String email, PersonalInfo info) {
        Enrollment e = editable(email);
        int age = Period.between(info.dateOfBirth(), LocalDate.now()).getYears();
        if (age < MIN_AGE || age > MAX_AGE) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Applicants must be between " + MIN_AGE + " and " + MAX_AGE + " years old");
        }
        e.setPersonalInfo(info);
        reprice(e);
        return repository.save(e);
    }

    public Enrollment saveCoverage(String email, Coverage coverage) {
        Enrollment e = editable(email);
        if (e.getPersonalInfo() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Complete personal information first");
        }
        if (plans.find(coverage.planId()).isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Unknown plan");
        }
        e.setCoverage(coverage);
        reprice(e);
        return repository.save(e);
    }

    public Enrollment saveBeneficiaries(String email, List<Beneficiary> beneficiaries) {
        Enrollment e = editable(email);
        int total = beneficiaries.stream().mapToInt(Beneficiary::percentage).sum();
        if (total != 100) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Beneficiary shares must add up to 100% (currently " + total + "%)");
        }
        e.setBeneficiaries(new ArrayList<>(beneficiaries));
        return repository.save(e);
    }

    public Enrollment submit(String email) {
        Enrollment e = repository.findByUserEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Nothing to submit yet"));
        if (e.getStatus() == EnrollmentStatus.SUBMITTED) {
            return e; // idempotent: a double-click or retry returns the same confirmation
        }
        if (e.getPersonalInfo() == null || e.getCoverage() == null || e.getBeneficiaries().isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Complete personal information, coverage and beneficiaries before submitting");
        }
        reprice(e);
        e.setStatus(EnrollmentStatus.SUBMITTED);
        e.setSubmittedAt(Instant.now());
        e.setConfirmationNumber(newConfirmationNumber());
        return repository.save(e);
    }

    private Enrollment editable(String email) {
        Enrollment e = repository.findByUserEmail(email).orElseGet(() -> new Enrollment(email));
        if (e.getStatus() == EnrollmentStatus.SUBMITTED) {
            throw new ApiException(HttpStatus.CONFLICT, "This enrolment has already been submitted");
        }
        return e;
    }

    private void reprice(Enrollment e) {
        if (e.getPersonalInfo() == null || e.getCoverage() == null) {
            return;
        }
        Plan plan = plans.find(e.getCoverage().planId())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Unknown plan"));
        e.setMonthlyPremium(calculator.monthlyPremium(
                plan, e.getCoverage(), e.getPersonalInfo().dateOfBirth(), LocalDate.now()));
    }

    private static String newConfirmationNumber() {
        // Unambiguous alphabet (no 0/O/1/I) so it is easy to read out over the phone
        String alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        StringBuilder sb = new StringBuilder("POL-");
        for (int i = 0; i < 8; i++) {
            sb.append(alphabet.charAt(RANDOM.nextInt(alphabet.length())));
        }
        return sb.toString();
    }
}

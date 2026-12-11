package com.example.insurance.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.insurance.model.Address;
import com.example.insurance.model.Beneficiary;
import com.example.insurance.model.Coverage;
import com.example.insurance.model.Enrollment;
import com.example.insurance.model.EnrollmentStatus;
import com.example.insurance.model.PersonalInfo;
import com.example.insurance.repository.EnrollmentRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EnrollmentServiceTest {
    private EnrollmentRepository repo;
    private EnrollmentService service;
    private Enrollment stored;

    @BeforeEach
    void setUp() {
        repo = mock(EnrollmentRepository.class);
        stored = null;
        when(repo.findByUserEmail("a@b.com")).thenAnswer(i -> Optional.ofNullable(stored));
        when(repo.save(any(Enrollment.class))).thenAnswer(i -> {
            stored = i.getArgument(0);
            return stored;
        });
        service = new EnrollmentService(repo, new PlanCatalog(), new PremiumCalculator());
    }

    private PersonalInfo person(LocalDate dob) {
        return new PersonalInfo("Ada", "Lovelace", dob, "555-0100",
                new Address("1 Main St", "Austin", "TX", "78701"));
    }

    @Test
    void rejectsUnderageApplicant() {
        var ex = assertThrows(ApiException.class,
                () -> service.savePersonalInfo("a@b.com", person(LocalDate.now().minusYears(10))));
        assertEquals(400, ex.getStatus().value());
    }

    @Test
    void coverageRequiresPersonalInfo() {
        assertThrows(ApiException.class,
                () -> service.saveCoverage("a@b.com", new Coverage("plus", 100_000, 20, false)));
    }

    @Test
    void beneficiarySharesMustTotal100() {
        assertThrows(ApiException.class, () -> service.saveBeneficiaries("a@b.com",
                List.of(new Beneficiary("Bob", "Spouse", 60))));
    }

    @Test
    void fullFlowSubmitsOnceAndLocksTheEnrolment() {
        service.savePersonalInfo("a@b.com", person(LocalDate.now().minusYears(35)));
        service.saveCoverage("a@b.com", new Coverage("plus", 250_000, 20, false));
        service.saveBeneficiaries("a@b.com", List.of(
                new Beneficiary("Bob", "Spouse", 70), new Beneficiary("Cy", "Child", 30)));

        Enrollment submitted = service.submit("a@b.com");
        assertEquals(EnrollmentStatus.SUBMITTED, submitted.getStatus());
        assertNotNull(submitted.getConfirmationNumber());
        assertNotNull(submitted.getMonthlyPremium());

        // submitting again returns the same confirmation; edits are rejected
        assertEquals(submitted.getConfirmationNumber(), service.submit("a@b.com").getConfirmationNumber());
        assertThrows(ApiException.class,
                () -> service.saveCoverage("a@b.com", new Coverage("plus", 100_000, 10, false)));
    }

    @Test
    void cannotSubmitIncompleteEnrolment() {
        service.savePersonalInfo("a@b.com", person(LocalDate.now().minusYears(35)));
        assertThrows(ApiException.class, () -> service.submit("a@b.com"));
    }
}

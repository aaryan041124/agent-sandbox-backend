package com.example.insurance.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/** One enrolment per user. Sections are filled in step by step; submit finalises it. */
@Document("enrollments")
public class Enrollment {
    @Id
    @JsonIgnore
    private String id;
    @Indexed(unique = true)
    @JsonIgnore
    private String userEmail;

    private EnrollmentStatus status = EnrollmentStatus.DRAFT;
    private PersonalInfo personalInfo;
    private Coverage coverage;
    private List<Beneficiary> beneficiaries = new ArrayList<>();
    private BigDecimal monthlyPremium;
    private String confirmationNumber;
    private Instant submittedAt;

    public Enrollment() {}

    public Enrollment(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getId() { return id; }
    public String getUserEmail() { return userEmail; }
    public EnrollmentStatus getStatus() { return status; }
    public void setStatus(EnrollmentStatus status) { this.status = status; }
    public PersonalInfo getPersonalInfo() { return personalInfo; }
    public void setPersonalInfo(PersonalInfo personalInfo) { this.personalInfo = personalInfo; }
    public Coverage getCoverage() { return coverage; }
    public void setCoverage(Coverage coverage) { this.coverage = coverage; }
    public List<Beneficiary> getBeneficiaries() { return beneficiaries; }
    public void setBeneficiaries(List<Beneficiary> beneficiaries) { this.beneficiaries = beneficiaries; }
    public BigDecimal getMonthlyPremium() { return monthlyPremium; }
    public void setMonthlyPremium(BigDecimal monthlyPremium) { this.monthlyPremium = monthlyPremium; }
    public String getConfirmationNumber() { return confirmationNumber; }
    public void setConfirmationNumber(String confirmationNumber) { this.confirmationNumber = confirmationNumber; }
    public Instant getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(Instant submittedAt) { this.submittedAt = submittedAt; }
}

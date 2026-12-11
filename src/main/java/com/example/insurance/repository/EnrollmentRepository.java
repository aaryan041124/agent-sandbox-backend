package com.example.insurance.repository;

import com.example.insurance.model.Enrollment;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface EnrollmentRepository extends MongoRepository<Enrollment, String> {
    Optional<Enrollment> findByUserEmail(String userEmail);
}

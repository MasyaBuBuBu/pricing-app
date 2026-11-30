package com.example.pricing.repo;

import com.example.pricing.model.Coefficient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CoefficientRepository extends JpaRepository<Coefficient, Long> {
    Optional<Coefficient> findByCode(String code);
}
package com.example.pricing.repo;

import com.example.pricing.model.CalculationRun;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CalculationRunRepository extends JpaRepository<CalculationRun, Long> {
}
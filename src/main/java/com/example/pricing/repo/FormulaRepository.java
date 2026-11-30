package com.example.pricing.repo;

import com.example.pricing.model.Formula;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FormulaRepository extends JpaRepository<Formula, Long> {
    List<Formula> findAllByOrderBySortOrderAsc();
    Optional<Formula> findBySlug(String slug);
}
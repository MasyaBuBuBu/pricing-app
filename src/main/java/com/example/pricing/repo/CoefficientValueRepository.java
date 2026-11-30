package com.example.pricing.repo;

import com.example.pricing.model.CoefficientValue;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CoefficientValueRepository extends JpaRepository<CoefficientValue, Long> {
    Optional<CoefficientValue> findTopByCoefficientIdOrderByValidFromDesc(Long coefficientId);
    List<CoefficientValue> findAllByCoefficientIdOrderByValidFromDesc(Long coefficientId);
}
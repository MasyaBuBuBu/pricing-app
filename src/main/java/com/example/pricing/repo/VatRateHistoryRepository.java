package com.example.pricing.repo;

import com.example.pricing.model.VatRateHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface VatRateHistoryRepository extends JpaRepository<VatRateHistory, Long> {
    Optional<VatRateHistory> findTopByOrderByValidFromDesc();
}
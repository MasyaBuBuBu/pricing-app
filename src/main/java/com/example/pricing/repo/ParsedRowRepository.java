package com.example.pricing.repo;

import com.example.pricing.model.ParsedRow;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ParsedRowRepository extends JpaRepository<ParsedRow, Long> {
    List<ParsedRow> findByUploadIdOrderByIdAsc(Long uploadId);
}
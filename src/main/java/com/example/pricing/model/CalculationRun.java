package com.example.pricing.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "calculation_runs")
@Getter
@Setter
@NoArgsConstructor
public class CalculationRun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime createdAt;
    private String username;
    private Long uploadId;

    /** К какой странице расчёта относится запуск: "fs", "nds", ... */
    private String page;

    @Lob
    private String resultJson;
    @Lob
    private String coefficientsJson;
    @Lob
    private String errorsJson;
}
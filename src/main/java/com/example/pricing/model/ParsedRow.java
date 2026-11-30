package com.example.pricing.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "parsed_rows")
@Getter
@Setter
@NoArgsConstructor
public class ParsedRow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JsonIgnore  // <--- ДОБАВЛЕНО: не передаем файл в JSON
    private UploadedFile upload;

    private String code;
    private String nomenclature;
    private String variant;

    @Column(precision = 19, scale = 2)
    private BigDecimal planCost;

    @Column(precision = 19, scale = 2)
    private BigDecimal pieceCost;

    @Column(precision = 19, scale = 4)
    private BigDecimal fabricMeters;
}
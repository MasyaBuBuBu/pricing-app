package com.example.pricing.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "coefficient_values")
public class CoefficientValue {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Coefficient coefficient;

    @Column(precision = 19, scale = 6)
    private BigDecimal value;

    private LocalDateTime validFrom;
    private String createdBy;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public Coefficient getCoefficient() { return coefficient; }
    public void setCoefficient(Coefficient coefficient) { this.coefficient = coefficient; }
    public BigDecimal getValue() { return value; }
    public void setValue(BigDecimal value) { this.value = value; }
    public LocalDateTime getValidFrom() { return validFrom; }
    public void setValidFrom(LocalDateTime validFrom) { this.validFrom = validFrom; }
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
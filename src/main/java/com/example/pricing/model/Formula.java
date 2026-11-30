package com.example.pricing.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "formulas")
@Getter
@Setter
@NoArgsConstructor
public class Formula {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Slug для URL: /calc/<slug>.html */
    @Column(unique = true, nullable = false)
    private String slug;

    /** Название: «Формула фабричной себестоимости (ФС)» */
    @Column(nullable = false)
    private String name;

    @Column(length = 2000)
    private String description;

    private Integer sortOrder;
}
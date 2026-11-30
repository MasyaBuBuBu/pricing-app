package com.example.pricing.service;

import com.example.pricing.model.CategoryPrice;
import com.example.pricing.model.Coefficient;
import com.example.pricing.model.CoefficientValue;
import com.example.pricing.repo.CategoryPriceRepository;
import com.example.pricing.repo.CoefficientRepository;
import com.example.pricing.repo.CoefficientValueRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class SettingsService {

    private final CoefficientRepository coefficientRepository;
    private final CoefficientValueRepository coefficientValueRepository;
    private final CategoryPriceRepository categoryPriceRepository;

    public SettingsService(CoefficientRepository coefficientRepository,
                           CoefficientValueRepository coefficientValueRepository,
                           CategoryPriceRepository categoryPriceRepository) {
        this.coefficientRepository = coefficientRepository;
        this.coefficientValueRepository = coefficientValueRepository;
        this.categoryPriceRepository = categoryPriceRepository;
    }

    // ===== Коэффициенты =====

    public BigDecimal getCurrentCoefficientValue(Long coefficientId) {
        return coefficientValueRepository.findAll().stream()
                .filter(cv -> cv.getCoefficient() != null
                        && cv.getCoefficient().getId() != null
                        && cv.getCoefficient().getId().equals(coefficientId))
                .max(Comparator.comparing(CoefficientValue::getValidFrom,
                        Comparator.nullsFirst(Comparator.naturalOrder())))
                .map(CoefficientValue::getValue)
                .orElse(BigDecimal.ONE);
    }

    public CoefficientValue saveCoefficientValue(Coefficient coefficient,
                                                 BigDecimal value,
                                                 String username) {
        CoefficientValue cv = new CoefficientValue();
        cv.setCoefficient(coefficient);
        cv.setValue(value);
        cv.setValidFrom(LocalDateTime.now());
        cv.setCreatedBy(username);
        cv.setCreatedAt(LocalDateTime.now());
        return coefficientValueRepository.save(cv);
    }

    public List<Coefficient> getAllCoefficients() {
        return coefficientRepository.findAll();
    }

    // ===== Цены категорий =====

    public BigDecimal getCurrentCategoryPrice(int category) {
        return categoryPriceRepository.findAll().stream()
                .filter(cp -> cp.getCategory() == category)
                .max(Comparator.comparing(CategoryPrice::getValidFrom,
                        Comparator.nullsFirst(Comparator.naturalOrder())))
                .map(CategoryPrice::getPrice)
                .orElse(BigDecimal.ZERO);
    }

    public CategoryPrice saveCategoryPrice(int category,
                                           BigDecimal price,
                                           String username) {
        CategoryPrice cp = new CategoryPrice();
        cp.setCategory(category);
        cp.setPrice(price);
        cp.setValidFrom(LocalDateTime.now());
        cp.setCreatedBy(username);
        cp.setCreatedAt(LocalDateTime.now());
        return categoryPriceRepository.save(cp);
    }
}
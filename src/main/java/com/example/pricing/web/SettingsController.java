package com.example.pricing.web;

import com.example.pricing.model.CategoryPrice;
import com.example.pricing.model.Coefficient;
import com.example.pricing.model.CoefficientValue;
import com.example.pricing.repo.CategoryPriceRepository;
import com.example.pricing.repo.CoefficientRepository;
import com.example.pricing.repo.CoefficientValueRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/settings")
public class SettingsController {

    private final CoefficientRepository coefficientRepository;
    private final CoefficientValueRepository coefficientValueRepository;
    private final CategoryPriceRepository categoryPriceRepository;

    public SettingsController(CoefficientRepository coefficientRepository,
                              CoefficientValueRepository coefficientValueRepository,
                              CategoryPriceRepository categoryPriceRepository) {
        this.coefficientRepository = coefficientRepository;
        this.coefficientValueRepository = coefficientValueRepository;
        this.categoryPriceRepository = categoryPriceRepository;
    }

    // ================= КОЭФФИЦИЕНТЫ =================

    @GetMapping("/coefficients")
    public List<CoefficientDto> getCoefficients() {
        List<CoefficientDto> result = new ArrayList<>();
        for (Coefficient c : coefficientRepository.findAll()) {
            BigDecimal current = coefficientValueRepository.findAll().stream()
                    .filter(cv -> cv.getCoefficient() != null
                            && cv.getCoefficient().getId() != null
                            && cv.getCoefficient().getId().equals(c.getId()))
                    .max(Comparator.comparing(CoefficientValue::getValidFrom,
                            Comparator.nullsFirst(Comparator.naturalOrder())))
                    .map(CoefficientValue::getValue)
                    .orElse(null);

            CoefficientDto dto = new CoefficientDto();
            dto.code = c.getCode();
            dto.name = c.getName();
            dto.value = current;
            result.add(dto);
        }
        return result;
    }

    @PostMapping("/coefficients")
    public ResponseEntity<?> saveCoefficients(@RequestBody List<CoefficientDto> items) {
        for (CoefficientDto item : items) {
            Coefficient c = coefficientRepository.findByCode(item.code).orElse(null);
            if (c == null) continue;

            CoefficientValue cv = new CoefficientValue();
            cv.setCoefficient(c);
            cv.setValue(item.value);
            cv.setValidFrom(LocalDateTime.now());
            cv.setCreatedBy(currentUsername());
            cv.setCreatedAt(LocalDateTime.now());
            coefficientValueRepository.save(cv);
        }
        return ResponseEntity.ok(Map.of("ok", true));
    }

    // ================= ЦЕНЫ КАТЕГОРИЙ =================

    @GetMapping("/category-prices")
    public List<CategoryPriceDto> getCategoryPrices() {
        List<CategoryPriceDto> result = new ArrayList<>();
        for (int cat = 0; cat <= 5; cat++) {
            final int category = cat;
            BigDecimal price = categoryPriceRepository.findAll().stream()
                    .filter(cp -> cp.getCategory() == category)
                    .max(Comparator.comparing(CategoryPrice::getValidFrom,
                            Comparator.nullsFirst(Comparator.naturalOrder())))
                    .map(CategoryPrice::getPrice)
                    .orElse(BigDecimal.ZERO);

            CategoryPriceDto dto = new CategoryPriceDto();
            dto.category = cat;
            dto.price = price;
            result.add(dto);
        }
        return result;
    }

    @PostMapping("/category-prices")
    public ResponseEntity<?> saveCategoryPrices(@RequestBody List<CategoryPriceDto> items) {
        for (CategoryPriceDto item : items) {
            CategoryPrice cp = new CategoryPrice();
            cp.setCategory(item.category);
            cp.setPrice(item.price);
            cp.setValidFrom(LocalDateTime.now());
            cp.setCreatedBy(currentUsername());
            cp.setCreatedAt(LocalDateTime.now());
            categoryPriceRepository.save(cp);
        }
        return ResponseEntity.ok(Map.of("ok", true));
    }

    // ================= helpers =================

    private String currentUsername() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return auth == null ? "anonymous" : auth.getName();
    }

    // ================= DTO =================

    public static class CoefficientDto {
        public String code;
        public String name;
        public BigDecimal value;
    }

    public static class CategoryPriceDto {
        public int category;
        public BigDecimal price;
    }
}
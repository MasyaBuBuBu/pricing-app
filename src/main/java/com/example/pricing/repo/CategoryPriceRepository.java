package com.example.pricing.repo;

import com.example.pricing.model.CategoryPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CategoryPriceRepository extends JpaRepository<CategoryPrice, Long> {
    Optional<CategoryPrice> findTopByCategoryOrderByValidFromDesc(int category);
    List<CategoryPrice> findAllByCategoryOrderByValidFromDesc(int category);
}
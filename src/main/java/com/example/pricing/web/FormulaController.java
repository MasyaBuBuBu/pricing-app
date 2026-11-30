package com.example.pricing.web;

import com.example.pricing.model.Formula;
import com.example.pricing.repo.FormulaRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/formulas")
public class FormulaController {

    private final FormulaRepository formulaRepository;

    public FormulaController(FormulaRepository formulaRepository) {
        this.formulaRepository = formulaRepository;
    }

    @GetMapping
    public List<Formula> list() {
        return formulaRepository.findAllByOrderBySortOrderAsc();
    }
}
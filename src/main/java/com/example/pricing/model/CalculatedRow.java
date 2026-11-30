package com.example.pricing.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class CalculatedRow {
    private String nomenclature;
    private String variant;
    private String categoryName; 
    private int categoryIndex;   
    private String actionName;   
    
    private BigDecimal ms;
    private BigDecimal tz;
    private BigDecimal fs;
    
    private BigDecimal priceAlliance; 
    private BigDecimal priceCat0;     
    private BigDecimal priceCat1;     
    private BigDecimal priceCat2;     
    private BigDecimal price;         

    private String fabric;
    private String guid;
    private String articul;
}
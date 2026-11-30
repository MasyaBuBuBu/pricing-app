package com.example.pricing.web;

import com.example.pricing.model.ParsedRow;
import com.example.pricing.repo.ParsedRowRepository;
import com.example.pricing.service.ExcelService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class UploadController {

    private final ExcelService excelService;
    private final ParsedRowRepository parsedRowRepository;

    public UploadController(ExcelService excelService, ParsedRowRepository parsedRowRepository) {
        this.excelService = excelService;
        this.parsedRowRepository = parsedRowRepository;
    }

    @PostMapping("/upload")
    public ResponseEntity<?> upload(@RequestParam("file") MultipartFile file,
                                    @RequestParam(value = "page", defaultValue = "fs") String page) {
        try {
            Map<String, Object> result = excelService.parseAndSave(file, page, currentUsername());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/upload/{uploadId}/rows")
    public ResponseEntity<?> getUploadedRows(@PathVariable Long uploadId) {
        List<ParsedRow> rows = parsedRowRepository.findByUploadIdOrderByIdAsc(uploadId);
        
        // Безопасно собираем данные в список из HashMap, чтобы не тянуть файл и не ломать компилятор
        List<Map<String, Object>> safeRows = new ArrayList<>();
        for (ParsedRow r : rows) {
            Map<String, Object> map = new HashMap<>();
            map.put("code", r.getCode() != null ? r.getCode() : "");
            map.put("nomenclature", r.getNomenclature() != null ? r.getNomenclature() : "");
            map.put("variant", r.getVariant() != null ? r.getVariant() : "");
            map.put("planCost", r.getPlanCost() != null ? r.getPlanCost() : BigDecimal.ZERO);
            map.put("pieceCost", r.getPieceCost() != null ? r.getPieceCost() : BigDecimal.ZERO);
            map.put("fabricMeters", r.getFabricMeters() != null ? r.getFabricMeters() : BigDecimal.ZERO);
            safeRows.add(map);
        }

        return ResponseEntity.ok(safeRows);
    }

    private String currentUsername() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return auth == null ? "anonymous" : auth.getName();
    }
}
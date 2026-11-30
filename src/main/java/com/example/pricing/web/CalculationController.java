package com.example.pricing.web;

import com.example.pricing.model.CalculatedRow;
import com.example.pricing.model.CalculationRun;
import com.example.pricing.model.CategoryPrice;
import com.example.pricing.repo.CalculationRunRepository;
import com.example.pricing.repo.CategoryPriceRepository;
import com.example.pricing.service.CalculationService;
import com.example.pricing.service.ExportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CalculationController {

    private final CalculationService calculationService;
    private final ExportService exportService;
    private final CategoryPriceRepository categoryPriceRepository;
    private final CalculationRunRepository calculationRunRepository;

    public CalculationController(CalculationService calculationService, ExportService exportService,
                                 CategoryPriceRepository categoryPriceRepository, CalculationRunRepository calculationRunRepository) {
        this.calculationService = calculationService;
        this.exportService = exportService;
        this.categoryPriceRepository = categoryPriceRepository;
        this.calculationRunRepository = calculationRunRepository;
    }

    private Map<Integer, BigDecimal> getPrices() {
        Map<Integer, BigDecimal> prices = new HashMap<>();
        for (CategoryPrice cp : categoryPriceRepository.findAll()) prices.put(cp.getCategory(), cp.getPrice());
        return prices;
    }

    private void saveHistory(CalculateRequest req, String page) {
        CalculationRun run = new CalculationRun();
        run.setCreatedAt(LocalDateTime.now());
        run.setUsername(SecurityContextHolder.getContext().getAuthentication().getName());
        run.setUploadId(req.uploadId);
        run.setPage(page);
        calculationRunRepository.save(run);
    }

    private ResponseEntity<byte[]> downloadResponse(byte[] file, String filename) {
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .contentType(MediaType.APPLICATION_OCTET_STREAM).body(file);
    }

    // --- ФС ---
    @PostMapping("/calculate")
    public ResponseEntity<?> calculateFs(@RequestBody CalculateRequest req) {
        List<CalculatedRow> rows = calculationService.calculateFs(req.uploadId, getPrices());
        saveHistory(req, "fs");
        return ResponseEntity.ok(rows);
    }
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportFs1C(@RequestParam Long uploadId) throws Exception {
        return downloadResponse(exportService.export1C_Category(calculationService.calculateFs(uploadId, getPrices())), "result_FS_1C.xlsx");
    }
    @GetMapping("/export/intermediate")
    public ResponseEntity<byte[]> exportFsIntermediate(@RequestParam Long uploadId) throws Exception {
        return downloadResponse(exportService.exportFsIntermediate(calculationService.calculateFs(uploadId, getPrices())), "result_FS_inter.xlsx");
    }

    // --- Альянс ---
    @PostMapping("/calculate-alliance")
    public ResponseEntity<?> calculateAlliance(@RequestBody CalculateRequest req) {
        List<CalculatedRow> rows = calculationService.calculateAlliance(req.uploadId, getPrices());
        saveHistory(req, "alliance");
        return ResponseEntity.ok(rows);
    }
    @GetMapping("/export-alliance")
    public ResponseEntity<byte[]> exportAlliance1C(@RequestParam Long uploadId) throws Exception {
        return downloadResponse(exportService.export1C_Category(calculationService.calculateAlliance(uploadId, getPrices())), "result_Alliance_1C.xlsx");
    }
    @GetMapping("/export-alliance/intermediate")
    public ResponseEntity<byte[]> exportAllianceIntermediate(@RequestParam Long uploadId) throws Exception {
        return downloadResponse(exportService.exportAllianceIntermediate(calculationService.calculateAlliance(uploadId, getPrices())), "result_Alliance_inter.xlsx");
    }

    // --- БЦ кат. ---
    @PostMapping("/calculate-bc-kat")
    public ResponseEntity<?> calculateBcKat(@RequestBody CalculateRequest req) {
        List<CalculatedRow> rows = calculationService.calculateBcKat(req.uploadId, getPrices());
        saveHistory(req, "bc-kat");
        return ResponseEntity.ok(rows);
    }
    @GetMapping("/export-bc-kat")
    public ResponseEntity<byte[]> exportBcKat1C(@RequestParam Long uploadId) throws Exception {
        return downloadResponse(exportService.export1C_Category(calculationService.calculateBcKat(uploadId, getPrices())), "result_BC_KAT_1C.xlsx");
    }
    @GetMapping("/export-bc-kat/intermediate")
    public ResponseEntity<byte[]> exportBcKatIntermediate(@RequestParam Long uploadId) throws Exception {
        return downloadResponse(exportService.exportBcKatIntermediate(calculationService.calculateBcKat(uploadId, getPrices())), "result_BC_KAT_inter.xlsx");
    }

    // --- БЦ БиВ ---
    @PostMapping("/calculate-bc-biv")
    public ResponseEntity<?> calculateBcBiv(@RequestBody CalculateRequest req) {
        List<CalculatedRow> rows = calculationService.calculateBcBiv(req.uploadId, getPrices());
        saveHistory(req, "bc-biv");
        return ResponseEntity.ok(rows);
    }
    @GetMapping("/export-bc-biv")
    public ResponseEntity<byte[]> exportBcBiv1C(@RequestParam Long uploadId) throws Exception {
        return downloadResponse(exportService.export1C_NoCategory(calculationService.calculateBcBiv(uploadId, getPrices())), "result_BC_BIV_1C.xlsx");
    }
    @GetMapping("/export-bc-biv/intermediate")
    public ResponseEntity<byte[]> exportBcBivIntermediate(@RequestParam Long uploadId) throws Exception {
        return downloadResponse(exportService.exportBcBivIntermediate(calculationService.calculateBcBiv(uploadId, getPrices())), "result_BC_BIV_inter.xlsx");
    }

    // --- БЦ ЛЦ ---
    @PostMapping("/calculate-bc-lc")
    public ResponseEntity<?> calculateBcLc(@RequestBody CalculateRequest req) {
        List<CalculatedRow> rows = calculationService.calculateBcLc(req.uploadId, getPrices());
        saveHistory(req, "bc-lc");
        return ResponseEntity.ok(rows);
    }
    @GetMapping("/export-bc-lc")
    public ResponseEntity<byte[]> exportBcLc1C(@RequestParam Long uploadId) throws Exception {
        return downloadResponse(exportService.export1C_NoCategory(calculationService.calculateBcLc(uploadId, getPrices())), "result_BC_LC_1C.xlsx");
    }
    @GetMapping("/export-bc-lc/intermediate")
    public ResponseEntity<byte[]> exportBcLcIntermediate(@RequestParam Long uploadId) throws Exception {
        return downloadResponse(exportService.exportBcLcIntermediate(calculationService.calculateBcLc(uploadId, getPrices())), "result_BC_LC_inter.xlsx");
    }

    // --- БЦ TL ---
    @PostMapping("/calculate-bc-tl")
    public ResponseEntity<?> calculateBcTl(@RequestBody CalculateRequest req) {
        List<CalculatedRow> rows = calculationService.calculateBcTl(req.uploadId, getPrices());
        saveHistory(req, "bc-tl");
        return ResponseEntity.ok(rows);
    }
    @GetMapping("/export-bc-tl")
    public ResponseEntity<byte[]> exportBcTl1C(@RequestParam Long uploadId) throws Exception {
        return downloadResponse(exportService.export1C_NoCategory(calculationService.calculateBcTl(uploadId, getPrices())), "result_BC_TL_1C.xlsx");
    }
    @GetMapping("/export-bc-tl/intermediate")
    public ResponseEntity<byte[]> exportBcTlIntermediate(@RequestParam Long uploadId) throws Exception {
        return downloadResponse(exportService.exportBcTlIntermediate(calculationService.calculateBcTl(uploadId, getPrices())), "result_BC_TL_inter.xlsx");
    }

    public static class CalculateRequest {
        public Long uploadId;
    }
}
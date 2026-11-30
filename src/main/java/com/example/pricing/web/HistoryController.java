package com.example.pricing.web;

import com.example.pricing.model.CalculationRun;
import com.example.pricing.model.CoefficientValue;
import com.example.pricing.model.UploadedFile;
import com.example.pricing.repo.CalculationRunRepository;
import com.example.pricing.repo.CategoryPriceRepository;
import com.example.pricing.repo.CoefficientValueRepository;
import com.example.pricing.repo.UploadedFileRepository;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/history")
public class HistoryController {

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final UploadedFileRepository fileRepo;
    private final CalculationRunRepository calcRepo;
    private final CoefficientValueRepository coeffRepo;
    private final CategoryPriceRepository priceRepo;

    public HistoryController(UploadedFileRepository fileRepo,
                             CalculationRunRepository calcRepo,
                             CoefficientValueRepository coeffRepo,
                             CategoryPriceRepository priceRepo) {
        this.fileRepo = fileRepo;
        this.calcRepo = calcRepo;
        this.coeffRepo = coeffRepo;
        this.priceRepo = priceRepo;
    }

    // ============ ИСТОРИЯ ЗАГРУЗОК ============
    @GetMapping(value = "/uploads/fs.txt", produces = "text/plain;charset=UTF-8")
    public ResponseEntity<String> uploadsFs() {
        StringBuilder sb = new StringBuilder();
        sb.append("История загрузок (Расчёт ФС)\n");
        sb.append("=".repeat(60)).append("\n\n");
        for (UploadedFile f : fileRepo.findAll()) {
            if (!"fs".equals(f.getPage())) continue;
            sb.append(String.format(
                "[%s] %s (%d байт), загрузил: %s%n",
                f.getUploadedAt() == null ? "-" : f.getUploadedAt().format(FMT),
                f.getFilename(), f.getSize(), f.getUploadedBy()
            ));
        }
        return txt(sb.toString(), "uploads_fs.txt");
    }

    // ============ ИСТОРИЯ РАСЧЁТОВ ============
    @GetMapping(value = "/calculations/fs.txt", produces = "text/plain;charset=UTF-8")
    public ResponseEntity<String> calcsFs() {
        StringBuilder sb = new StringBuilder();
        sb.append("История расчётов (Расчёт ФС)\n");
        sb.append("=".repeat(60)).append("\n\n");
        for (CalculationRun c : calcRepo.findAll()) {
            if (!"fs".equals(c.getPage())) continue;
            sb.append(String.format(
                "[%s] рассчитал: %s, файл id: %s%n",
                c.getCreatedAt() == null ? "-" : c.getCreatedAt().format(FMT),
                c.getUsername(), c.getUploadId()
            ));
        }
        return txt(sb.toString(), "calculations_fs.txt");
    }

    // ============ ИСТОРИЯ ИЗМЕНЕНИЙ (коэффициенты + цены категорий) ============
    @GetMapping(value = "/changes/fs.txt", produces = "text/plain;charset=UTF-8")
    public ResponseEntity<String> changesFs() {
        StringBuilder sb = new StringBuilder();
        sb.append("История изменений (Расчёт ФС)\n");
        sb.append("=".repeat(60)).append("\n\n");

        sb.append("--- Коэффициенты ---\n");
        List<CoefficientValue> coeffs = coeffRepo.findAll();
        for (CoefficientValue cv : coeffs) {
            sb.append(String.format(
                "[%s] %s = %s, изменил: %s%n",
                cv.getCreatedAt() == null ? "-" : cv.getCreatedAt().format(FMT),
                cv.getCoefficient().getName(),
                cv.getValue(), cv.getCreatedBy()
            ));
        }

        sb.append("\n--- Цены категорий ткани ---\n");
        priceRepo.findAll().forEach(cp -> sb.append(String.format(
            "[%s] Категория %d = %s, изменил: %s%n",
            cp.getCreatedAt() == null ? "-" : cp.getCreatedAt().format(FMT),
            cp.getCategory(), cp.getPrice(), cp.getCreatedBy()
        )));
        return txt(sb.toString(), "changes_fs.txt");
    }

    private ResponseEntity<String> txt(String body, String filename) {
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
            .body(body);
    }
}
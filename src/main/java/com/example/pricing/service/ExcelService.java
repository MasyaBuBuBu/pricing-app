package com.example.pricing.service;

import com.example.pricing.model.ParsedRow;
import com.example.pricing.model.UploadedFile;
import com.example.pricing.repo.ParsedRowRepository;
import com.example.pricing.repo.UploadedFileRepository;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Service
public class ExcelService {

    private final UploadedFileRepository uploadedFileRepository;
    private final ParsedRowRepository parsedRowRepository;

    public ExcelService(UploadedFileRepository uploadedFileRepository, ParsedRowRepository parsedRowRepository) {
        this.uploadedFileRepository = uploadedFileRepository;
        this.parsedRowRepository = parsedRowRepository;
    }

    public Map<String, Object> parseAndSave(MultipartFile file, String page, String username) throws Exception {
        UploadedFile uploadedFile = new UploadedFile();
        uploadedFile.setFilename(file.getOriginalFilename());
        uploadedFile.setContentType(file.getContentType());
        uploadedFile.setSize(file.getSize());
        uploadedFile.setUploadedAt(LocalDateTime.now());
        uploadedFile.setUploadedBy(username);
        uploadedFile.setPage(page);
        uploadedFile.setContent(file.getBytes());
        uploadedFile = uploadedFileRepository.save(uploadedFile);

        int rowCount = 0;
        try (InputStream in = file.getInputStream(); Workbook workbook = WorkbookFactory.create(in)) {
            Sheet sheet = workbook.getSheetAt(0);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                String nomenclature = getCellString(row, 0);
                if (nomenclature == null || nomenclature.isBlank()) continue;

                ParsedRow r = new ParsedRow();
                r.setUpload(uploadedFile);
                r.setNomenclature(nomenclature);            // Индекс 0 (Номенклатура)
                r.setVariant(getCellString(row, 1));        // Индекс 1 (ВИ)
                r.setPlanCost(getCellDecimal(row, 2));      // Индекс 2 (ПС)
                r.setPieceCost(getCellDecimal(row, 3));     // Индекс 3 (СО)
                r.setFabricMeters(getCellDecimal(row, 4));  // Индекс 4 (РТ)
                parsedRowRepository.save(r);
                rowCount++;
            }
        }
        return Map.of("uploadId", uploadedFile.getId(), "rows", rowCount);
    }

    private String getCellString(Row row, int idx) {
        Cell c = row.getCell(idx);
        if (c == null) return null;
        if (c.getCellType() == CellType.NUMERIC) {
            double d = c.getNumericCellValue();
            if (d == Math.floor(d)) return String.valueOf((long) d);
            return String.valueOf(d);
        }
        return c.toString();
    }

    private BigDecimal getCellDecimal(Row row, int idx) {
        Cell c = row.getCell(idx);
        if (c == null) return BigDecimal.ZERO;
        if (c.getCellType() == CellType.NUMERIC) {
            return BigDecimal.valueOf(c.getNumericCellValue());
        }
        try {
            return new BigDecimal(c.getStringCellValue().replace(",", ".").trim());
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }
}
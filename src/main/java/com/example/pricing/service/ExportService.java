package com.example.pricing.service;

import com.example.pricing.model.CalculatedRow;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ExportService {

    // 1С для ФС, Альянс, БЦ кат (с колонкой Категория)
    public byte[] export1C_Category(List<CalculatedRow> rows) throws IOException {
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("Лист1");
            String[] headers = {
                "Номенклатура (Код или Номенклатура)", 
                "Вариант исполнения", 
                "Категория", 
                "Ткань", 
                "Цена", 
                "ГУИД", 
                "Артикул"
            };
            Row header = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) header.createCell(i).setCellValue(headers[i]);

            Set<String> seen = new HashSet<>();
            int r = 1;
            for (CalculatedRow row : rows) {
                String uniqueKey = row.getNomenclature() + "_" + row.getVariant() + "_" + row.getCategoryName() + "_" + row.getPrice();
                if (seen.contains(uniqueKey)) continue;
                seen.add(uniqueKey);

                Row xr = sheet.createRow(r++);
                xr.createCell(0).setCellValue(row.getNomenclature());
                xr.createCell(1).setCellValue(row.getVariant());
                xr.createCell(2).setCellValue(row.getCategoryName());
                xr.createCell(3).setCellValue("");
                xr.createCell(4).setCellValue(row.getPrice().doubleValue());
                xr.createCell(5).setCellValue("");
                xr.createCell(6).setCellValue("");
            }
            wb.write(out);
            return out.toByteArray();
        }
    }

    // 1С для БЦ БиВ, ЛЦ, TL (с прочерками)
    public byte[] export1C_NoCategory(List<CalculatedRow> rows) throws IOException {
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("Лист1");
            String[] headers = {
                "Номенклатура (Код или Наименов.)", 
                "Вариант исполнения", 
                "- - - - - - - - - - - - -", 
                "Ткань", 
                "Цена", 
                "ГУИД"
            };
            Row header = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) header.createCell(i).setCellValue(headers[i]);

            Set<String> seen = new HashSet<>();
            int r = 1;
            for (CalculatedRow row : rows) {
                String uniqueKey = row.getNomenclature() + "_" + row.getVariant() + "_" + row.getPrice();
                if (seen.contains(uniqueKey)) continue;
                seen.add(uniqueKey);

                Row xr = sheet.createRow(r++);
                xr.createCell(0).setCellValue(row.getNomenclature());
                xr.createCell(1).setCellValue(row.getVariant());
                xr.createCell(2).setCellValue("");
                xr.createCell(3).setCellValue("");
                xr.createCell(4).setCellValue(row.getPrice().doubleValue());
                xr.createCell(5).setCellValue("");
            }
            wb.write(out);
            return out.toByteArray();
        }
    }

    // Промежуточная таблица для ФС
    public byte[] exportFsIntermediate(List<CalculatedRow> rows) throws IOException {
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("Расчет ФС");
            String[] headers = {"Номенклатура", "Вариант исполнения", "Категория ткани", "МС", "ТЗ", "ФС"};
            Row header = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) header.createCell(i).setCellValue(headers[i]);
            int r = 1;
            for (CalculatedRow row : rows) {
                Row xr = sheet.createRow(r++);
                xr.createCell(0).setCellValue(row.getNomenclature());
                xr.createCell(1).setCellValue(row.getVariant());
                xr.createCell(2).setCellValue(row.getCategoryName());
                xr.createCell(3).setCellValue(row.getMs().doubleValue());
                xr.createCell(4).setCellValue(row.getTz().doubleValue());
                xr.createCell(5).setCellValue(row.getFs().doubleValue());
            }
            wb.write(out);
            return out.toByteArray();
        }
    }

    // Промежуточная таблица для Альянса
    public byte[] exportAllianceIntermediate(List<CalculatedRow> rows) throws IOException {
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("Расчет Альянс");
            String[] headers = {"Номенклатура", "Вариант исполнения", "Категория ткани", "МС", "ТЗ", "ФС", "Цена Альянс"};
            Row header = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) header.createCell(i).setCellValue(headers[i]);
            int r = 1;
            for (CalculatedRow row : rows) {
                Row xr = sheet.createRow(r++);
                xr.createCell(0).setCellValue(row.getNomenclature());
                xr.createCell(1).setCellValue(row.getVariant());
                xr.createCell(2).setCellValue(row.getCategoryName());
                xr.createCell(3).setCellValue(row.getMs().doubleValue());
                xr.createCell(4).setCellValue(row.getTz().doubleValue());
                xr.createCell(5).setCellValue(row.getFs().doubleValue());
                xr.createCell(6).setCellValue(row.getPriceAlliance().doubleValue());
            }
            wb.write(out);
            return out.toByteArray();
        }
    }

    // Промежуточная таблица для БЦ кат
    public byte[] exportBcKatIntermediate(List<CalculatedRow> rows) throws IOException {
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("БЦ кат");
            String[] headers = {"Номенклатура", "Вариант исполнения", "Категория ткани", "МС", "ТЗ", "ФС", "Цена Альянс", "Цена БЦ кат."};
            Row header = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) header.createCell(i).setCellValue(headers[i]);
            int r = 1;
            for (CalculatedRow row : rows) {
                Row xr = sheet.createRow(r++);
                xr.createCell(0).setCellValue(row.getNomenclature());
                xr.createCell(1).setCellValue(row.getVariant());
                xr.createCell(2).setCellValue(row.getCategoryName());
                xr.createCell(3).setCellValue(row.getMs().doubleValue());
                xr.createCell(4).setCellValue(row.getTz().doubleValue());
                xr.createCell(5).setCellValue(row.getFs().doubleValue());
                xr.createCell(6).setCellValue(row.getPriceAlliance().doubleValue());
                xr.createCell(7).setCellValue(row.getPrice().doubleValue());
            }
            wb.write(out);
            return out.toByteArray();
        }
    }

    // Промежуточная таблица для БЦ БиВ
    public byte[] exportBcBivIntermediate(List<CalculatedRow> rows) throws IOException {
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("БЦ БиВ");
            String[] headers = {"Номенклатура", "Вариант исполнения", "Вид акции", "МС", "ТЗ", "ФС", "Цена Альянс", "Цена Категория 0", "Цена БЦ БиВ"};
            Row header = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) header.createCell(i).setCellValue(headers[i]);
            int r = 1;
            for (CalculatedRow row : rows) {
                Row xr = sheet.createRow(r++);
                xr.createCell(0).setCellValue(row.getNomenclature());
                xr.createCell(1).setCellValue(row.getVariant());
                xr.createCell(2).setCellValue(row.getActionName());
                xr.createCell(3).setCellValue(row.getMs().doubleValue());
                xr.createCell(4).setCellValue(row.getTz().doubleValue());
                xr.createCell(5).setCellValue(row.getFs().doubleValue());
                xr.createCell(6).setCellValue(row.getPriceAlliance().doubleValue());
                xr.createCell(7).setCellValue(row.getPriceCat0().doubleValue());
                xr.createCell(8).setCellValue(row.getPrice().doubleValue());
            }
            wb.write(out);
            return out.toByteArray();
        }
    }

    // Промежуточная таблица для БЦ ЛЦ
    public byte[] exportBcLcIntermediate(List<CalculatedRow> rows) throws IOException {
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("БЦ ЛЦ");
            String[] headers = {"Номенклатура", "Вариант исполнения", "Вид акции", "МС", "ТЗ", "ФС", "Цена Альянс", "Цена Категория 0", "Цена Категория 1", "Цена БЦ ЛЦ"};
            Row header = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) header.createCell(i).setCellValue(headers[i]);
            int r = 1;
            for (CalculatedRow row : rows) {
                Row xr = sheet.createRow(r++);
                xr.createCell(0).setCellValue(row.getNomenclature());
                xr.createCell(1).setCellValue(row.getVariant());
                xr.createCell(2).setCellValue(row.getActionName());
                xr.createCell(3).setCellValue(row.getMs().doubleValue());
                xr.createCell(4).setCellValue(row.getTz().doubleValue());
                xr.createCell(5).setCellValue(row.getFs().doubleValue());
                xr.createCell(6).setCellValue(row.getPriceAlliance().doubleValue());
                xr.createCell(7).setCellValue(row.getPriceCat0().doubleValue());
                xr.createCell(8).setCellValue(row.getPriceCat1().doubleValue());
                xr.createCell(9).setCellValue(row.getPrice().doubleValue());
            }
            wb.write(out);
            return out.toByteArray();
        }
    }

    // Промежуточная таблица для БЦ TL
    public byte[] exportBcTlIntermediate(List<CalculatedRow> rows) throws IOException {
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("БЦ TL");
            String[] headers = {"Номенклатура", "Вариант исполнения", "Вид акции", "МС", "ТЗ", "ФС", "Цена Альянс", "Цена Категория 1", "Цена Категория 2", "Цена БЦ TL"};
            Row header = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) header.createCell(i).setCellValue(headers[i]);
            int r = 1;
            for (CalculatedRow row : rows) {
                Row xr = sheet.createRow(r++);
                xr.createCell(0).setCellValue(row.getNomenclature());
                xr.createCell(1).setCellValue(row.getVariant());
                xr.createCell(2).setCellValue(row.getActionName());
                xr.createCell(3).setCellValue(row.getMs().doubleValue());
                xr.createCell(4).setCellValue(row.getTz().doubleValue());
                xr.createCell(5).setCellValue(row.getFs().doubleValue());
                xr.createCell(6).setCellValue(row.getPriceAlliance().doubleValue());
                xr.createCell(7).setCellValue(row.getPriceCat1().doubleValue());
                xr.createCell(8).setCellValue(row.getPriceCat2().doubleValue());
                xr.createCell(9).setCellValue(row.getPrice().doubleValue());
            }
            wb.write(out);
            return out.toByteArray();
        }
    }
}
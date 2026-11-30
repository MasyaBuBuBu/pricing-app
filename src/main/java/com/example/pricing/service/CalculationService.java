package com.example.pricing.service;

import com.example.pricing.model.CalculatedRow;
import com.example.pricing.model.CoefficientValue;
import com.example.pricing.model.ParsedRow;
import com.example.pricing.repo.CoefficientValueRepository;
import com.example.pricing.repo.ParsedRowRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CalculationService {

    private final ParsedRowRepository parsedRowRepository;
    private final CoefficientValueRepository coefficientValueRepository;

    public CalculationService(ParsedRowRepository parsedRowRepository, CoefficientValueRepository coefficientValueRepository) {
        this.parsedRowRepository = parsedRowRepository;
        this.coefficientValueRepository = coefficientValueRepository;
    }

    private Map<String, BigDecimal> getCoefficients() {
        Map<String, BigDecimal> coeffs = new HashMap<>();
        for (CoefficientValue cv : coefficientValueRepository.findAll()) {
            if (cv.getCoefficient() != null) coeffs.put(cv.getCoefficient().getCode(), cv.getValue());
        }
        return coeffs;
    }

    private BigDecimal roundToHundreds(BigDecimal value) {
        return value.divide(new BigDecimal("100"), 0, RoundingMode.HALF_UP).multiply(new BigDecimal("100"));
    }

    private BigDecimal getBoxSum(Map<String, BigDecimal> coeffs) {
        return coeffs.getOrDefault("box_120", BigDecimal.ZERO)
                .add(coeffs.getOrDefault("box_140", BigDecimal.ZERO))
                .add(coeffs.getOrDefault("box_155", BigDecimal.ZERO))
                .add(coeffs.getOrDefault("box_180", BigDecimal.ZERO));
    }

    private BigDecimal nullSafe(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }

    private CalculatedRow calcBaseRow(ParsedRow r, int catIndex, Map<Integer, BigDecimal> prices, Map<String, BigDecimal> coeffs) {
        BigDecimal catPrice = prices.getOrDefault(catIndex, BigDecimal.ZERO);
        BigDecimal ps = nullSafe(r.getPlanCost());
        BigDecimal rt = nullSafe(r.getFabricMeters());
        BigDecimal so = nullSafe(r.getPieceCost());

        BigDecimal kUpakovka = coeffs.getOrDefault("packaging", new BigDecimal("1.05"));
        BigDecimal kNds = coeffs.getOrDefault("nds", new BigDecimal("1.22"));
        if (kNds.compareTo(BigDecimal.ZERO) == 0) kNds = BigDecimal.ONE;
        BigDecimal kLogisticsIn = coeffs.getOrDefault("logistics_internal", BigDecimal.ONE);
        BigDecimal kNalogi = coeffs.getOrDefault("taxes", new BigDecimal("1.39"));
        BigDecimal kOtchisleniya = coeffs.getOrDefault("deductions", new BigDecimal("1.3"));
        BigDecimal kOffice = coeffs.getOrDefault("office", new BigDecimal("1.2"));
        BigDecimal kProfit = coeffs.getOrDefault("profit", new BigDecimal("1.05"));
        BigDecimal kLogisticsEx = coeffs.getOrDefault("logistics_external", BigDecimal.ONE);
        BigDecimal kDelivery = coeffs.getOrDefault("delivery", BigDecimal.ZERO);

        BigDecimal msWithNds = ps.multiply(kUpakovka).add(rt.multiply(catPrice));
        BigDecimal ms = msWithNds.divide(kNds, 4, RoundingMode.HALF_UP).multiply(kLogisticsIn);

        BigDecimal fzp = so.multiply(kNalogi).multiply(kOtchisleniya);
        BigDecimal tz = fzp.add(fzp.multiply(kOffice));

        BigDecimal fsNoCp = ms.add(tz);
        BigDecimal fs = fsNoCp.multiply(kProfit).multiply(kLogisticsEx).setScale(2, RoundingMode.HALF_UP);

        BigDecimal alliance = fs.multiply(kNds).add(kDelivery).setScale(2, RoundingMode.HALF_UP);

        CalculatedRow cr = new CalculatedRow();
        cr.setNomenclature(r.getNomenclature());
        cr.setVariant(r.getVariant());
        cr.setCategoryName("Категория " + catIndex);
        cr.setCategoryIndex(catIndex);
        cr.setMs(ms.setScale(2, RoundingMode.HALF_UP));
        cr.setTz(tz.setScale(2, RoundingMode.HALF_UP));
        cr.setFs(fs);
        cr.setPriceAlliance(alliance);
        return cr;
    }

    @Transactional(readOnly = true)
    public List<CalculatedRow> calculateFs(Long uploadId, Map<Integer, BigDecimal> prices) {
        Map<String, BigDecimal> coeffs = getCoefficients();
        List<CalculatedRow> result = new ArrayList<>();
        for (ParsedRow r : parsedRowRepository.findByUploadIdOrderByIdAsc(uploadId)) {
            for (int cat = 0; cat <= 5; cat++) {
                CalculatedRow cr = calcBaseRow(r, cat, prices, coeffs);
                cr.setPrice(cr.getFs().setScale(0, RoundingMode.HALF_UP));
                result.add(cr);
            }
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<CalculatedRow> calculateAlliance(Long uploadId, Map<Integer, BigDecimal> prices) {
        Map<String, BigDecimal> coeffs = getCoefficients();
        List<CalculatedRow> result = new ArrayList<>();
        for (ParsedRow r : parsedRowRepository.findByUploadIdOrderByIdAsc(uploadId)) {
            for (int cat = 0; cat <= 5; cat++) {
                CalculatedRow cr = calcBaseRow(r, cat, prices, coeffs);
                cr.setPrice(cr.getPriceAlliance().setScale(0, RoundingMode.HALF_UP));
                result.add(cr);
            }
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<CalculatedRow> calculateBcKat(Long uploadId, Map<Integer, BigDecimal> prices) {
        Map<String, BigDecimal> coeffs = getCoefficients();
        BigDecimal kProfitMarkup = coeffs.getOrDefault("profit_markup", new BigDecimal("2.5"));
        BigDecimal boxSum = getBoxSum(coeffs);
        List<CalculatedRow> result = new ArrayList<>();
        for (ParsedRow r : parsedRowRepository.findByUploadIdOrderByIdAsc(uploadId)) {
            for (int cat = 0; cat <= 5; cat++) {
                CalculatedRow cr = calcBaseRow(r, cat, prices, coeffs);
                BigDecimal bcKat = cr.getPriceAlliance().multiply(kProfitMarkup).add(boxSum);
                cr.setPrice(bcKat.setScale(0, RoundingMode.HALF_UP));
                cr.setActionName("БЦ кат.");
                result.add(cr);
            }
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<CalculatedRow> calculateBcBiv(Long uploadId, Map<Integer, BigDecimal> prices) {
        Map<String, BigDecimal> coeffs = getCoefficients();
        BigDecimal kProfitMarkup = coeffs.getOrDefault("profit_markup", new BigDecimal("2.5"));
        BigDecimal kPromo = coeffs.getOrDefault("promo_biv", new BigDecimal("0.95"));
        BigDecimal kNdsCis = coeffs.getOrDefault("nds_cis", BigDecimal.ONE);
        BigDecimal boxSum = getBoxSum(coeffs);
        List<CalculatedRow> result = new ArrayList<>();
        
        for (ParsedRow r : parsedRowRepository.findByUploadIdOrderByIdAsc(uploadId)) {
            CalculatedRow cr0 = calcBaseRow(r, 0, prices, coeffs);
            BigDecimal bcKat0 = cr0.getPriceAlliance().multiply(kProfitMarkup);
            BigDecimal biv = bcKat0.multiply(kPromo).divide(kNdsCis, 2, RoundingMode.HALF_UP);
            biv = roundToHundreds(biv).add(boxSum);

            CalculatedRow cr = new CalculatedRow();
            cr.setNomenclature(r.getNomenclature());
            cr.setVariant(r.getVariant());
            cr.setActionName("БиВ");
            cr.setMs(cr0.getMs());
            cr.setTz(cr0.getTz());
            cr.setFs(cr0.getFs());
            cr.setPriceAlliance(cr0.getPriceAlliance());
            cr.setPriceCat0(bcKat0.setScale(2, RoundingMode.HALF_UP));
            cr.setPrice(biv.setScale(0, RoundingMode.HALF_UP));
            result.add(cr);
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<CalculatedRow> calculateBcLc(Long uploadId, Map<Integer, BigDecimal> prices) {
        Map<String, BigDecimal> coeffs = getCoefficients();
        BigDecimal kProfitMarkup = coeffs.getOrDefault("profit_markup", new BigDecimal("2.5"));
        BigDecimal kNdsCis = coeffs.getOrDefault("nds_cis", BigDecimal.ONE);
        BigDecimal boxSum = getBoxSum(coeffs);
        List<CalculatedRow> result = new ArrayList<>();
        
        for (ParsedRow r : parsedRowRepository.findByUploadIdOrderByIdAsc(uploadId)) {
            CalculatedRow cr0 = calcBaseRow(r, 0, prices, coeffs);
            CalculatedRow cr1 = calcBaseRow(r, 1, prices, coeffs);
            BigDecimal bcKat0 = cr0.getPriceAlliance().multiply(kProfitMarkup);
            BigDecimal bcKat1 = cr1.getPriceAlliance().multiply(kProfitMarkup);
            BigDecimal lc = bcKat0.add(bcKat1).divide(new BigDecimal("2"), 2, RoundingMode.HALF_UP).divide(kNdsCis, 2, RoundingMode.HALF_UP);
            lc = roundToHundreds(lc).add(boxSum);

            CalculatedRow cr = new CalculatedRow();
            cr.setNomenclature(r.getNomenclature());
            cr.setVariant(r.getVariant());
            cr.setActionName("ЛЦ");
            cr.setMs(cr0.getMs());
            cr.setTz(cr0.getTz());
            cr.setFs(cr0.getFs());
            cr.setPriceAlliance(cr0.getPriceAlliance());
            cr.setPriceCat0(bcKat0.setScale(2, RoundingMode.HALF_UP));
            cr.setPriceCat1(bcKat1.setScale(2, RoundingMode.HALF_UP));
            cr.setPrice(lc.setScale(0, RoundingMode.HALF_UP));
            result.add(cr);
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<CalculatedRow> calculateBcTl(Long uploadId, Map<Integer, BigDecimal> prices) {
        Map<String, BigDecimal> coeffs = getCoefficients();
        BigDecimal kProfitMarkup = coeffs.getOrDefault("profit_markup", new BigDecimal("2.5"));
        BigDecimal kNdsCis = coeffs.getOrDefault("nds_cis", BigDecimal.ONE);
        BigDecimal boxSum = getBoxSum(coeffs);
        List<CalculatedRow> result = new ArrayList<>();
        
        for (ParsedRow r : parsedRowRepository.findByUploadIdOrderByIdAsc(uploadId)) {
            CalculatedRow cr1 = calcBaseRow(r, 1, prices, coeffs);
            CalculatedRow cr2 = calcBaseRow(r, 2, prices, coeffs);
            BigDecimal bcKat1 = cr1.getPriceAlliance().multiply(kProfitMarkup);
            BigDecimal bcKat2 = cr2.getPriceAlliance().multiply(kProfitMarkup);
            BigDecimal tl = bcKat1.add(bcKat2).divide(new BigDecimal("2"), 2, RoundingMode.HALF_UP).divide(kNdsCis, 2, RoundingMode.HALF_UP);
            tl = roundToHundreds(tl).add(boxSum);

            CalculatedRow cr = new CalculatedRow();
            cr.setNomenclature(r.getNomenclature());
            cr.setVariant(r.getVariant());
            cr.setActionName("TL");
            cr.setMs(cr1.getMs());
            cr.setTz(cr1.getTz());
            cr.setFs(cr1.getFs());
            cr.setPriceAlliance(cr1.getPriceAlliance());
            cr.setPriceCat1(bcKat1.setScale(2, RoundingMode.HALF_UP));
            cr.setPriceCat2(bcKat2.setScale(2, RoundingMode.HALF_UP));
            cr.setPrice(tl.setScale(0, RoundingMode.HALF_UP));
            result.add(cr);
        }
        return result;
    }
}
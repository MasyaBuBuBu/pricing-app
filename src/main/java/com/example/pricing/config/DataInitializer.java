package com.example.pricing.config;

import com.example.pricing.model.AppUser;
import com.example.pricing.model.Coefficient;
import com.example.pricing.model.CoefficientValue;
import com.example.pricing.model.Formula;
import com.example.pricing.repo.CoefficientRepository;
import com.example.pricing.repo.CoefficientValueRepository;
import com.example.pricing.repo.FormulaRepository;
import com.example.pricing.repo.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final FormulaRepository formulaRepository;
    private final CoefficientRepository coefficientRepository;
    private final CoefficientValueRepository coefficientValueRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, FormulaRepository formulaRepository,
                           CoefficientRepository coefficientRepository, CoefficientValueRepository coefficientValueRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.formulaRepository = formulaRepository;
        this.coefficientRepository = coefficientRepository;
        this.coefficientValueRepository = coefficientValueRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.findByUsername("admin").isEmpty()) {
            AppUser admin = new AppUser();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole("ADMIN");
            userRepository.save(admin);
        }
        if (userRepository.findByUsername("manager").isEmpty()) {
            AppUser manager = new AppUser();
            manager.setUsername("manager");
            manager.setPassword(passwordEncoder.encode("manager123"));
            manager.setRole("USER");
            userRepository.save(manager);
        }

        // Формулы
        createFormulaIfMissing("fs", "ФС", 1, "ФС – фабричная себестоимость...<br><br><b>ФС = ((((ПС * <i>К</i> упаковка) + (РТ * Кат.цена 0/1/2/3/4/5)) / <i>К</i> НДС) * <i>К</i> логистика (внутренняя) + ((СО * <i>К</i> налоги * <i>К</i> отчисления) + (СО * <i>К</i> налоги * <i>К</i> отчисления * <i>К</i> офисные расходы))) * <i>К</i> целевая прибыль * <i>К</i> логистика (внешняя)</b>");
        
        createFormulaIfMissing("alliance", "Цена Альянс", 2, "Цена \"Альянс\" — цена продажи внутри Холдинга. Приравнивается к стоимости ФС с добавлением НДС.<br><br><b>Цена Альянс = ФС * <i>К</i> НДС + Доставка</b>");

        createFormulaIfMissing("bc-kat", "БЦ кат.", 3, "БЦ кат. – Базовая цена категорийная. Основная цена для расчета категорийных цен для оптовых клиентов. Считает цену по 6 категориям ткани от 0 до 5.<br><br><b>БЦ кат. = (ФС + НДС) * <i>К</i> прибыли + ящик 120 + ящик 140 + ящик 155 + ящик 180</b>");

        createFormulaIfMissing("bc-biv", "БЦ БиВ", 4, "БЦ БиВ – Базовая цена акции «Быстро и Выгодно». Базовая оптовая акционная цена на самую недорогую ткань. Устанавливается на конкретный ВИ номенклатуры и рассчитывается путем скидки от цены БЦ кат. 0. Финальная цена округляется до сотен.<br><br><b>БЦ БиВ = БЦ кат.0 * <i>К</i> акция БиВ / <i>К</i> НДС СНГ + ящики</b>");

        createFormulaIfMissing("bc-lc", "БЦ ЛЦ", 5, "БЦ ЛЦ - Базовая цена акции «Лучшая цена». Соответствует средней цене между 0 и 1 категориями. Устанавливается на конкретный ВИ номенклатуры. Финальная цена округляется до сотен.<br><br><b>БЦ ЛЦ = ((БЦ кат.0) + (БЦ кат.1)) / 2 / <i>К</i> НДС СНГ + ящики</b>");

        createFormulaIfMissing("bc-tl", "БЦ TL", 6, "БЦ TL - Базовая цена акции «TOP LOOK». Соответствует средней цене между 1 и 2 категориями. Устанавливается на конкретный ВИ номенклатуры. Финальная цена округляется до сотен.<br><br><b>БЦ TL = ((БЦ кат.1) + (БЦ кат.2)) / 2 / <i>К</i> НДС СНГ + ящики</b>");

        // Коэффициенты
        createCoeffIfMissing("packaging", "К упаковка", 1, "1.05");
        createCoeffIfMissing("nds", "К НДС", 2, "1.22");
        createCoeffIfMissing("logistics_internal", "К логистика (внутренняя)", 3, "1.0");
        createCoeffIfMissing("taxes", "К налоги", 4, "1.39");
        createCoeffIfMissing("deductions", "К отчисления", 5, "1.3");
        createCoeffIfMissing("office", "К офисные расходы", 6, "1.2");
        createCoeffIfMissing("profit", "К целевая прибыль", 7, "1.05");
        createCoeffIfMissing("logistics_external", "К логистика (внешняя)", 8, "1.0");
        createCoeffIfMissing("delivery", "Доставка", 9, "0");
        
        // Новые коэффициенты
        createCoeffIfMissing("profit_markup", "К прибыли", 10, "2.5");
        createCoeffIfMissing("nds_cis", "К НДС СНГ", 11, "1.0");
        createCoeffIfMissing("box_120", "ящик 120", 12, "0");
        createCoeffIfMissing("box_140", "ящик 140", 13, "0");
        createCoeffIfMissing("box_155", "ящик 155", 14, "0");
        createCoeffIfMissing("box_180", "ящик 180", 15, "0");
        createCoeffIfMissing("promo_biv", "К акция БиВ", 16, "0.95");
    }

    private void createFormulaIfMissing(String slug, String name, int order, String description) {
        if (formulaRepository.findBySlug(slug).isEmpty()) {
            Formula f = new Formula();
            f.setSlug(slug);
            f.setName(name);
            f.setDescription(description);
            f.setSortOrder(order);
            formulaRepository.save(f);
        }
    }

    private void createCoeffIfMissing(String code, String name, int order, String defaultVal) {
        Coefficient c = coefficientRepository.findByCode(code).orElseGet(() -> {
            Coefficient nc = new Coefficient();
            nc.setCode(code);
            nc.setName(name);
            nc.setSortOrder(order);
            return coefficientRepository.save(nc);
        });

        if (coefficientValueRepository.findAll().stream().noneMatch(v -> v.getCoefficient().getId().equals(c.getId()))) {
            CoefficientValue cv = new CoefficientValue();
            cv.setCoefficient(c);
            cv.setValue(new BigDecimal(defaultVal));
            cv.setValidFrom(LocalDateTime.now());
            cv.setCreatedAt(LocalDateTime.now());
            cv.setCreatedBy("system");
            coefficientValueRepository.save(cv);
        }
    }
}
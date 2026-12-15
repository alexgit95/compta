package com.example.demo.service;

import com.example.demo.model.AppSetting;
import com.example.demo.repository.AppSettingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AppSettingService {

    /** Key: total monthly salary used as the Sankey source in Budget. */
    public static final String KEY_BUDGET_SALARY = "sankey.budget.salary";
    /** Key: monthly courses (groceries) budget used as a special Sankey node in Budget. */
    public static final String KEY_BUDGET_COURSES = "sankey.budget.courses";
    /** Key: manually entered number of shopping trips remaining in the month stored in KEY_SHOPPING_COUNT_MONTH. */
    public static final String KEY_SHOPPING_COUNT = "budget.shopping.count";
    /** Key: month (yyyyMM) the manual shopping count applies to. */
    public static final String KEY_SHOPPING_COUNT_MONTH = "budget.shopping.count.month";

    private final AppSettingRepository repository;

    public List<AppSetting> findAll() {
        return repository.findAll();
    }

    public BigDecimal getNumeric(String key, BigDecimal defaultValue) {
        return repository.findById(key)
                .map(AppSetting::getNumericValue)
                .filter(v -> v != null)
                .orElse(defaultValue);
    }

    @Transactional
    public void saveNumeric(String key, String label, BigDecimal value) {
        AppSetting setting = repository.findById(key)
                .orElseGet(() -> new AppSetting(key, label, value));
        setting.setLabel(label);
        setting.setNumericValue(value);
        repository.save(setting);
    }

    @Transactional
    public void saveShoppingCount(int count, YearMonth month) {
        saveNumeric(KEY_SHOPPING_COUNT, "Courses restantes (saisie manuelle)", BigDecimal.valueOf(count));
        saveNumeric(KEY_SHOPPING_COUNT_MONTH, "Mois des courses restantes (yyyyMM)",
                BigDecimal.valueOf(month.getYear() * 100L + month.getMonthValue()));
    }

    /** Returns the manual count only if it was saved for the given month. */
    public Optional<Integer> getShoppingCount(YearMonth month) {
        BigDecimal stored = getNumeric(KEY_SHOPPING_COUNT_MONTH, null);
        BigDecimal count = getNumeric(KEY_SHOPPING_COUNT, null);
        if (stored == null || count == null
                || stored.longValue() != month.getYear() * 100L + month.getMonthValue()) {
            return Optional.empty();
        }
        return Optional.of(count.intValue());
    }

    @Transactional
    public void ensureDefaults() {
        if (!repository.existsById(KEY_BUDGET_SALARY)) {
            repository.save(new AppSetting(KEY_BUDGET_SALARY, "Salaire mensuel total (€)", BigDecimal.ZERO));
        }
        if (!repository.existsById(KEY_BUDGET_COURSES)) {
            repository.save(new AppSetting(KEY_BUDGET_COURSES, "Budget courses mensuelles (€)", BigDecimal.ZERO));
        }
    }
}

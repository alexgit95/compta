package com.example.demo.service;

import com.example.demo.model.RecurringExpense;
import com.example.demo.repository.RecurringExpenseRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:budgettestdb;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect"
})
@Transactional
class BudgetServiceTest {

    @Autowired
    private BudgetService budgetService;

    @Autowired
    private RecurringExpenseRepository expenseRepository;

    private void expense(String label, String amount, int day) {
        RecurringExpense e = new RecurringExpense();
        e.setLabel(label);
        e.setAmount(new BigDecimal(amount));
        e.setDayOfMonth(day);
        expenseRepository.save(e);
    }

    @Test
    void todaysExpenseIsNotDeducted() {
        expenseRepository.deleteAll();
        expense("Prélèvement", "200", 15);
        expense("Futur", "50", 20);

        LocalDate today = LocalDate.of(2026, 12, 15);
        Map<LocalDate, BigDecimal> p = budgetService.projectBalance(new BigDecimal("1000"), today);

        assertEquals(0, new BigDecimal("1000").compareTo(p.get(today)));
        assertEquals(0, new BigDecimal("1000").compareTo(p.get(LocalDate.of(2026, 12, 19))));
        assertEquals(0, new BigDecimal("950").compareTo(p.get(LocalDate.of(2026, 12, 20))));
        assertEquals(0, new BigDecimal("950").compareTo(p.get(LocalDate.of(2026, 12, 31))));
    }

    @Test
    void pastExpensesAreIgnored() {
        expenseRepository.deleteAll();
        expense("Passé", "300", 3);

        LocalDate today = LocalDate.of(2026, 12, 15);
        Map<LocalDate, BigDecimal> p = budgetService.projectBalance(new BigDecimal("500"), today);

        assertEquals(0, new BigDecimal("500").compareTo(p.get(LocalDate.of(2026, 12, 31))));
    }
}

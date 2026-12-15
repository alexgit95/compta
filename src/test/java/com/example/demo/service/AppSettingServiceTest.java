package com.example.demo.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:settingtestdb;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect"
})
@Transactional
class AppSettingServiceTest {

    @Autowired
    private AppSettingService appSettingService;

    @Test
    void shoppingCountIsReturnedForSavedMonth() {
        YearMonth month = YearMonth.of(2026, 12);
        appSettingService.saveShoppingCount(3, month);

        assertEquals(3, appSettingService.getShoppingCount(month).orElseThrow());
    }

    @Test
    void shoppingCountIsIgnoredForAnotherMonth() {
        appSettingService.saveShoppingCount(3, YearMonth.of(2026, 11));

        assertTrue(appSettingService.getShoppingCount(YearMonth.of(2026, 12)).isEmpty());
    }

    @Test
    void shoppingCountAbsentByDefault() {
        assertTrue(appSettingService.getShoppingCount(YearMonth.of(2026, 12)).isEmpty());
    }
}

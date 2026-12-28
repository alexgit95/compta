package com.example.demo.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

/** Supprime les anciennes tables d'authentification (login, passkeys). À retirer une fois la migration faite. */
@Slf4j
@Component
@Order(0)
@RequiredArgsConstructor
public class LegacyAuthTablesCleanup implements CommandLineRunner {

    static final List<String> LEGACY_TABLES = List.of("app_user", "user_credentials", "user_entities");

    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) {
        for (String table : LEGACY_TABLES) {
            jdbcTemplate.execute("DROP TABLE IF EXISTS " + table);
        }
        log.info("Anciennes tables d'authentification supprimées : {}", LEGACY_TABLES);
    }
}

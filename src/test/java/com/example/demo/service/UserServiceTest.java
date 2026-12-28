package com.example.demo.service;

import com.example.demo.config.LegacyAuthTablesCleanup;
import com.example.demo.model.Role;
import com.example.demo.repository.AppUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:userdb;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect"
})
class UserServiceTest {

    @Autowired
    private UserService userService;

    @Autowired
    private AppUserRepository userRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private LegacyAuthTablesCleanup cleanup;

    @BeforeEach
    void clean() {
        userRepository.deleteAll();
    }

    private int tableCount(String table) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE LOWER(TABLE_NAME) = ?", Integer.class, table);
        return count == null ? 0 : count;
    }

    @Test
    void emailIsNormalizedAndLookedUpCaseInsensitively() {
        userService.createUser("  Alice@Example.COM ", Role.EDITOR);

        assertEquals(Role.EDITOR, userService.findByEmail("alice@example.com").orElseThrow().getRole());
        assertEquals(Role.EDITOR, userService.findByEmail("ALICE@example.com").orElseThrow().getRole());
    }

    @Test
    void invalidOrDuplicateEmailIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> userService.createUser("pas-un-email", Role.VIEWER));
        userService.createUser("bob@example.com", Role.VIEWER);
        assertThrows(IllegalArgumentException.class, () -> userService.createUser("BOB@example.com", Role.VIEWER));
    }

    @Test
    void unknownEmailIsNotFound() {
        assertTrue(userService.findByEmail("inconnu@example.com").isEmpty());
    }

    @Test
    void ensureAdminCreatesAdminWhenNoneExists() {
        assertTrue(userService.ensureAdmin("Admin@Example.com"));
        assertEquals(Role.ADMIN, userService.findByEmail("admin@example.com").orElseThrow().getRole());
    }

    @Test
    void ensureAdminPromotesExistingUserWhenNoAdmin() {
        userService.createUser("viewer@example.com", Role.VIEWER);

        assertTrue(userService.ensureAdmin("viewer@example.com"));
        assertEquals(Role.ADMIN, userService.findByEmail("viewer@example.com").orElseThrow().getRole());
        assertEquals(1, userRepository.count());
    }

    @Test
    void ensureAdminDoesNothingWhenAnAdminExists() {
        userService.createUser("root@example.com", Role.ADMIN);

        assertFalse(userService.ensureAdmin("autre@example.com"));
        assertTrue(userService.findByEmail("autre@example.com").isEmpty());
    }

    @Test
    void lastAdminCannotBeDeletedNorDemoted() {
        Long adminId = userService.createUser("root@example.com", Role.ADMIN).getId();

        assertThrows(IllegalStateException.class, () -> userService.deleteUser(adminId));
        assertThrows(IllegalStateException.class, () -> userService.updateRole(adminId, Role.VIEWER));
        assertEquals(Role.ADMIN, userService.findByEmail("root@example.com").orElseThrow().getRole());
    }

    @Test
    void adminCanBeRemovedWhenAnotherAdminExists() {
        Long first = userService.createUser("a@example.com", Role.ADMIN).getId();
        userService.createUser("b@example.com", Role.ADMIN);

        userService.updateRole(first, Role.VIEWER);
        assertEquals(Role.VIEWER, userService.findByEmail("a@example.com").orElseThrow().getRole());
    }

    @Test
    void legacyTablesAreDroppedAndCleanupIsIdempotent() {
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS user_entities (id INT)");
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS user_credentials (id INT)");
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS app_user (id INT)");
        assertEquals(1, tableCount("user_entities"));

        cleanup.run();
        cleanup.run();

        assertEquals(0, tableCount("user_entities"));
        assertEquals(0, tableCount("user_credentials"));
        assertEquals(0, tableCount("app_user"));
        assertEquals(1, tableCount("access_user"));
    }
}

package com.dongduk.likelion;

import com.fasterxml.jackson.databind.JsonNode;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "server.address=127.0.0.1")
@ActiveProfiles("local")
@EnabledIfEnvironmentVariable(named = "DB_TEST_URL", matches = "jdbc:postgresql:.+")
class InfrastructureSmokeTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private Flyway flyway;

    @Autowired
    private TestRestTemplate http;

    @DynamicPropertySource
    static void useTestDatabase(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> System.getenv("DB_TEST_URL"));
    }

    @Test
    void connectsToPostgresAndValidatesFlyway() {
        assertThat(jdbcTemplate.queryForObject("SELECT 1", Integer.class)).isEqualTo(1);
        flyway.validate();
    }

    @Test
    void migratesSchemaAndLoadsInitialData() {
        assertThat(jdbcTemplate.queryForList("""
                SELECT version FROM flyway_schema_history WHERE success ORDER BY installed_rank
                """, String.class)).startsWith("1", "2", "3", "4");
        assertThat(jdbcTemplate.queryForList("""
                SELECT table_name FROM information_schema.tables
                WHERE table_schema = current_schema() AND table_type = 'BASE TABLE'
                """, String.class)).contains(
                "generations", "executives", "events", "projects", "project_members", "project_images",
                "project_awards", "activity_categories", "activities", "activity_images");
        assertThat(jdbcTemplate.queryForList("""
                SELECT count(e.id)
                FROM generations g LEFT JOIN executives e ON e.generation_id = g.id
                GROUP BY g.id ORDER BY g.number DESC
                """, Long.class)).containsExactly(7L, 9L, 9L);
        assertThat(jdbcTemplate.queryForList("""
                SELECT code FROM activity_categories ORDER BY display_order
                """, String.class)).containsExactly(
                "OT", "REGULAR_SESSION", "MT", "IDEATHON", "JOINT_HACKATHON", "CENTRAL_HACKATHON");
        assertThat(jdbcTemplate.queryForObject("""
                SELECT count(*) FROM executives
                WHERE position = 'PRESIDENT' AND is_track_leader AND profile_image_url IS NULL
                """, Long.class)).isEqualTo(3L);
        assertThat(jdbcTemplate.queryForObject("SELECT count(*) FROM projects", Long.class)).isZero();
        assertThat(jdbcTemplate.queryForObject("SELECT count(*) FROM activities", Long.class)).isZero();
    }

    @Test
    void rejectsActivityMonthOutsideCalendarRange() {
        assertThatThrownBy(() -> jdbcTemplate.update("""
                INSERT INTO activities (category_id, title, description, display_month, display_order)
                SELECT id, 'Fixture', 'Fixture', 13, 1 FROM activity_categories WHERE code = 'OT'
                """))
                .isInstanceOf(DataIntegrityViolationException.class)
                .rootCause()
                .isInstanceOfSatisfying(SQLException.class,
                        error -> assertThat(error.getSQLState()).isEqualTo("23514"));
    }

    @Test
    void servesOpenApiAndSwaggerUiOverHttp() {
        ResponseEntity<JsonNode> openApi = http.getForEntity("/v3/api-docs", JsonNode.class);
        assertThat(openApi.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(openApi.getBody()).isNotNull();
        assertThat(openApi.getBody().at("/info/version").asText()).isEqualTo("v1");

        ResponseEntity<String> swaggerUi = http.getForEntity("/swagger-ui/index.html", String.class);
        assertThat(swaggerUi.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(swaggerUi.getBody()).contains("Swagger UI");

        ResponseEntity<JsonNode> generations = http.getForEntity("/api/v1/generations", JsonNode.class);
        assertThat(generations.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(generations.getBody()).isNotNull();
        assertThat(generations.getBody().at("/0/number").asInt()).isEqualTo(14);
    }
}

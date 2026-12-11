package com.dongduk.likelion;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=${DB_TEST_URL}")
@AutoConfigureMockMvc
@ActiveProfiles("local")
@EnabledIfEnvironmentVariable(named = "DB_TEST_URL", matches = "jdbc:postgresql:.+")
@Transactional
@Sql("/db/fixtures/activities.sql")
class ActivityApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void listsAllSixCategoriesInDisplayOrder() throws Exception {
        mockMvc.perform(get("/api/v1/activity-categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", contains(
                        "OT", "REGULAR_SESSION", "MT", "IDEATHON", "JOINT_HACKATHON", "CENTRAL_HACKATHON")))
                .andExpect(jsonPath("$[*].displayOrder", contains(1, 2, 3, 4, 5, 6)));
    }

    @Test
    void listsActivitiesInGenerationCategoryAndDisplayOrder() throws Exception {
        mockMvc.perform(get("/api/v1/activities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", contains(201, 202, 203, 204, 205)))
                .andExpect(jsonPath("$[0].displayMonth").value(3))
                .andExpect(jsonPath("$[0].activityDate").value("2026-03-10"))
                .andExpect(jsonPath("$[0].thumbnailUrl").value("https://example.com/ot-1.webp"))
                .andExpect(jsonPath("$[0].images[*].displayOrder", contains(1, 2)))
                .andExpect(jsonPath("$[1].images", hasSize(0)))
                .andExpect(jsonPath("$[1].thumbnailUrl").value(nullValue()))
                .andExpect(jsonPath("$[4].generation").value(nullValue()));
    }

    @Test
    void filtersByCategoryAndGenerationAndReturnsAllMatchingActivities() throws Exception {
        mockMvc.perform(get("/api/v1/activities").param("category", "OT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", contains(201, 202, 204)));

        mockMvc.perform(get("/api/v1/activities").param("generation", "14"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", contains(201, 202, 203)));

        mockMvc.perform(get("/api/v1/activities").param("category", "OT").param("generation", "14"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", contains(201, 202)));
    }

    @Test
    void returnsEmptyArraysForCategoriesWithoutActivitiesAndUnknownCodes() throws Exception {
        for (String code : new String[]{"MT", "UNKNOWN"}) {
            mockMvc.perform(get("/api/v1/activities").param("category", code))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }
    }

    @Test
    void supportsNewCategoryCodesAddedInTheDatabase() throws Exception {
        jdbcTemplate.update("INSERT INTO activity_categories (code, name, display_order) VALUES (?, ?, ?)",
                "WORKSHOP", "워크숍", 7);
        jdbcTemplate.update("""
                INSERT INTO activities (category_id, title, description, display_order)
                SELECT id, '워크숍', '테스트 설명', 1 FROM activity_categories WHERE code = 'WORKSHOP'
                """);

        mockMvc.perform(get("/api/v1/activities").param("category", "WORKSHOP"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].categoryName").value("워크숍"));
    }

    @Test
    void returnsActivityDetailsWithCategoryAndSortedImages() throws Exception {
        mockMvc.perform(get("/api/v1/activities/{id}", 201))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.category.code").value("OT"))
                .andExpect(jsonPath("$.generation").value(14))
                .andExpect(jsonPath("$.displayMonth").value(3))
                .andExpect(jsonPath("$.images[0].altText").value("OT 단체 사진"))
                .andExpect(jsonPath("$.images[*].imageUrl", contains(
                        "https://example.com/ot-1.webp", "https://example.com/ot-2.webp")));
    }

    @Test
    void returnsNotFoundForAnUnknownActivity() throws Exception {
        mockMvc.perform(get("/api/v1/activities/{id}", 999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void validatesCategoryAndGenerationFilters() throws Exception {
        mockMvc.perform(get("/api/v1/activities").param("category", "A".repeat(51)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));

        mockMvc.perform(get("/api/v1/activities").param("generation", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test
    void documentsAllActivityEndpoints() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/activity-categories'].get.responses['200']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/activities'].get.responses['400']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/activities/{id}'].get.responses['404']").exists());
    }
}

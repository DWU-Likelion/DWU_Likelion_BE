package com.dongduk.likelion;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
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
@Sql("/db/fixtures/projects.sql")
class ProjectApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listsProjectsWithDefaultOrderAndPresentationSlides() throws Exception {
        mockMvc.perform(get("/api/v1/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].id", contains(103, 101, 104)))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(9))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.content[0].awarded").value(false))
                .andExpect(jsonPath("$.content[0].awards[0].awardType").value("FINALIST"))
                .andExpect(jsonPath("$.content[0].pptImages", hasSize(0)))
                .andExpect(jsonPath("$.content[0].thumbnailUrl").value(nullValue()))
                .andExpect(jsonPath("$.content[0].totalSlides").value(0))
                .andExpect(jsonPath("$.content[1].awarded").value(true))
                .andExpect(jsonPath("$.content[1].thumbnailUrl").value("https://example.com/slide-1.webp"))
                .andExpect(jsonPath("$.content[1].pptImages", contains(
                        "https://example.com/slide-1.webp", "https://example.com/slide-2.webp")))
                .andExpect(jsonPath("$.content[1].totalSlides").value(2))
                .andExpect(jsonPath("$.content[1].presentationFileUrl").doesNotHaveJsonPath());
    }

    @Test
    void paginatesWithAFilteredTotal() throws Exception {
        mockMvc.perform(get("/api/v1/projects")
                        .param("generation", "14").param("page", "1").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].id", contains(101)))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(1))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.first").value(false))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    void combinesEventGenerationAndAwardFilters() throws Exception {
        mockMvc.perform(get("/api/v1/projects")
                        .param("generation", "14").param("eventId", "101").param("awarded", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].id", contains(101)));

        mockMvc.perform(get("/api/v1/projects").param("eventId", "101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].id", contains(101, 104)));

        mockMvc.perform(get("/api/v1/projects").param("awarded", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].id", contains(103, 104)));
    }

    @Test
    void returnsAnEmptyPageForUnknownEvent() throws Exception {
        mockMvc.perform(get("/api/v1/projects").param("eventId", "999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.totalPages").value(0));
    }

    @Test
    void returnsProjectDetailsWithOrderedMembersSlidesAndPhotos() throws Exception {
        mockMvc.perform(get("/api/v1/projects/{id}", 101))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("상세 소개"))
                .andExpect(jsonPath("$.members", contains("첫째 팀원", "둘째 팀원")))
                .andExpect(jsonPath("$.awards[*].awardType", contains("FINALIST", "EXCELLENCE")))
                .andExpect(jsonPath("$.pptImages", contains(
                        "https://example.com/slide-1.webp", "https://example.com/slide-2.webp")))
                .andExpect(jsonPath("$.totalSlides").value(2))
                .andExpect(jsonPath("$.presentationFileUrl").value("https://example.com/test.pdf"))
                .andExpect(jsonPath("$.presentationFileType").value("PDF"))
                .andExpect(jsonPath("$.projectPhotos", contains(
                        "https://example.com/photo-1.jpg", "https://example.com/photo-2.jpg")));
    }

    @Test
    void returnsEmptyCollectionsForProjectsWithoutPresentationMaterials() throws Exception {
        mockMvc.perform(get("/api/v1/projects/{id}", 104))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.awarded").value(false))
                .andExpect(jsonPath("$.members", hasSize(0)))
                .andExpect(jsonPath("$.awards", hasSize(0)))
                .andExpect(jsonPath("$.projectPhotos", hasSize(0)))
                .andExpect(jsonPath("$.pptImages", hasSize(0)))
                .andExpect(jsonPath("$.totalSlides").value(0))
                .andExpect(jsonPath("$.presentationFileUrl").value(nullValue()))
                .andExpect(jsonPath("$.presentationFileType").value(nullValue()));
    }

    @Test
    void returnsNotFoundForMissingProject() throws Exception {
        mockMvc.perform(get("/api/v1/projects/{id}", 999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @ParameterizedTest
    @CsvSource({"page,-1", "size,0", "size,51", "generation,0", "eventId,-1", "awarded,invalid"})
    void rejectsInvalidProjectFilters(String parameter, String value) throws Exception {
        mockMvc.perform(get("/api/v1/projects").param(parameter, value))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test
    void listsEventsInDateOrderWithUndatedEventsLast() throws Exception {
        mockMvc.perform(get("/api/v1/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", contains(101, 102)))
                .andExpect(jsonPath("$[0].heldAt").value("2026-08-01"))
                .andExpect(jsonPath("$[1].heldAt").value(nullValue()));
    }

    @Test
    void documentsProjectEndpointsAndSlideFields() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/projects'].get.responses['400']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/projects/{id}'].get.responses['404']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/events'].get.responses['200']").exists())
                .andExpect(jsonPath("$.components.schemas.Summary.properties.totalSlides").exists())
                .andExpect(jsonPath("$.components.schemas.Detail.properties.presentationFileType").exists());
    }
}

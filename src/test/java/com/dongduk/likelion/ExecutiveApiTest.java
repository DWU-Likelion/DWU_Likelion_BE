package com.dongduk.likelion;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.stream.IntStream;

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
class ExecutiveApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listsGenerationsNewestFirst() throws Exception {
        mockMvc.perform(get("/api/v1/generations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].number", contains(14, 13, 12)))
                .andExpect(jsonPath("$[*].year", contains(2026, 2025, 2024)));
    }

    @Test
    void listsAllExecutivesAndPreservesDualRoles() throws Exception {
        mockMvc.perform(get("/api/v1/executives"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(25)))
                .andExpect(jsonPath("$[0].generation").value(14))
                .andExpect(jsonPath("$[7].generation").value(13))
                .andExpect(jsonPath("$[16].generation").value(12))
                .andExpect(jsonPath("$[0].position").value("PRESIDENT"))
                .andExpect(jsonPath("$[0].trackLeader").value(true))
                .andExpect(jsonPath("$[0].roleLabel").value("대표 · FE 파트장"))
                .andExpect(jsonPath("$[0].profileImageUrl").value(nullValue()))
                .andExpect(jsonPath("$[1].roleLabel").value("부대표 · PD 파트장"))
                .andExpect(jsonPath("$[2].roleLabel").value("BE 파트장"))
                .andExpect(jsonPath("$[4].roleLabel").value("FE 운영진"));
    }

    @ParameterizedTest
    @CsvSource({"14,7", "13,9", "12,9"})
    void filtersByGenerationAndSortsByDisplayOrder(int generation, int size) throws Exception {
        Integer[] displayOrders = IntStream.rangeClosed(1, size).boxed().toArray(Integer[]::new);

        mockMvc.perform(get("/api/v1/executives").param("generation", Integer.toString(generation)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(size)))
                .andExpect(jsonPath("$[0].generation").value(generation))
                .andExpect(jsonPath("$[*].displayOrder", contains(displayOrders)));
    }

    @Test
    void returnsAnEmptyArrayForUnknownGeneration() throws Exception {
        mockMvc.perform(get("/api/v1/executives").param("generation", "99"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "invalid", "2147483648"})
    void returnsBadRequestForInvalidGeneration(String generation) throws Exception {
        mockMvc.perform(get("/api/v1/executives").param("generation", generation))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"))
                .andExpect(jsonPath("$.message").isString());
    }

    @Test
    void documentsTheEndpointsAndTheirResponses() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/generations'].get.responses['200']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/executives'].get.parameters[0].name").value("generation"))
                .andExpect(jsonPath("$.paths['/api/v1/executives'].get.responses['400']").exists());
    }
}

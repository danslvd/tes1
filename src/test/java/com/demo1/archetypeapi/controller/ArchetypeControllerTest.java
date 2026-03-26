package com.demo1.archetypeapi.controller;

import com.demo1.archetypeapi.dto.CreateProjectResponse;
import com.demo1.archetypeapi.exception.ProjectCreationException;
import com.demo1.archetypeapi.service.ProjectService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ArchetypeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProjectService projectService;

    private static final String API_URL = "/api/v1/projects";
    private static final String API_KEY = "changeme"; // matches application.yml default

    @Test
    void shouldReturn401WhenNoApiKey() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "groupId", "com.test",
                "artifactId", "test-app"
        ));

        mockMvc.perform(post(API_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturn401WhenInvalidApiKey() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "groupId", "com.test",
                "artifactId", "test-app"
        ));

        mockMvc.perform(post(API_URL)
                        .header("X-API-Key", "wrong-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturn400WhenMissingRequiredFields() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of());

        mockMvc.perform(post(API_URL)
                        .header("X-API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Failed"));
    }

    @Test
    void shouldReturn400WhenInvalidGroupId() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "groupId", "123invalid",
                "artifactId", "test-app"
        ));

        mockMvc.perform(post(API_URL)
                        .header("X-API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("groupId"));
    }

    @Test
    void shouldReturn201OnSuccess() throws Exception {
        CreateProjectResponse response = CreateProjectResponse.builder()
                .repositoryUrl("https://github.com/testorg/test-app")
                .artifactId("test-app")
                .status("CREATED")
                .build();

        when(projectService.createProject(any())).thenReturn(response);

        String body = objectMapper.writeValueAsString(Map.of(
                "groupId", "com.test.batch",
                "artifactId", "test-app"
        ));

        mockMvc.perform(post(API_URL)
                        .header("X-API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.repositoryUrl").value("https://github.com/testorg/test-app"))
                .andExpect(jsonPath("$.artifactId").value("test-app"))
                .andExpect(jsonPath("$.status").value("CREATED"));
    }

    @Test
    void shouldReturn409WhenRepoAlreadyExists() throws Exception {
        when(projectService.createProject(any()))
                .thenThrow(new ProjectCreationException("Repository 'test-app' already exists on GitHub"));

        String body = objectMapper.writeValueAsString(Map.of(
                "groupId", "com.test.batch",
                "artifactId", "test-app"
        ));

        mockMvc.perform(post(API_URL)
                        .header("X-API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Repository 'test-app' already exists on GitHub"));
    }

    @Test
    void shouldReturn500OnUnexpectedError() throws Exception {
        when(projectService.createProject(any()))
                .thenThrow(new ProjectCreationException("Maven archetype:generate failed with exit code 1"));

        String body = objectMapper.writeValueAsString(Map.of(
                "groupId", "com.test.batch",
                "artifactId", "test-app"
        ));

        mockMvc.perform(post(API_URL)
                        .header("X-API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isInternalServerError());
    }
}

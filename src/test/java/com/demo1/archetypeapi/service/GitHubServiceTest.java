package com.demo1.archetypeapi.service;

import com.demo1.archetypeapi.config.AppProperties;
import com.demo1.archetypeapi.exception.ProjectCreationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GitHubServiceTest {

    private GitHubService gitHubService;

    @BeforeEach
    void setUp() {
        AppProperties props = new AppProperties();
        props.getGithub().setApiUrl("https://api.github.com");
        props.getGithub().setToken("");
        gitHubService = new GitHubService(props);
    }

    @Test
    void shouldThrowWhenTokenNotConfigured() {
        Path dummyPath = Path.of(System.getProperty("java.io.tmpdir"), "dummy");

        assertThatThrownBy(() -> gitHubService.createAndPush(dummyPath, "test-repo", "desc"))
                .isInstanceOf(ProjectCreationException.class)
                .hasMessageContaining("GitHub token is not configured");
    }
}

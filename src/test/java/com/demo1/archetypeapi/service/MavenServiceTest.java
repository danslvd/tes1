package com.demo1.archetypeapi.service;

import com.demo1.archetypeapi.config.AppProperties;
import com.demo1.archetypeapi.dto.CreateProjectRequest;
import com.demo1.archetypeapi.exception.ProjectCreationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MavenServiceTest {

    private MavenService mavenService;

    @BeforeEach
    void setUp() {
        AppProperties props = new AppProperties();
        props.setMavenHome("mvn");
        props.getArchetype().setGroupId("com.demo1.archetypes");
        props.getArchetype().setArtifactId("spring-batch-archetype");
        props.getArchetype().setVersion("1.0.0-SNAPSHOT");
        props.getArchetype().getDefaults().setJavaVersion("17");
        props.getArchetype().getDefaults().setSpringBootVersion("3.5.0");
        props.getArchetype().getDefaults().setSpringCloudVersion("2025.0.0");

        mavenService = new MavenService(props);
    }

    @Test
    void shouldThrowWhenMavenNotAvailable() {
        AppProperties props = new AppProperties();
        props.setMavenHome("/nonexistent/path/mvn");
        MavenService service = new MavenService(props);

        CreateProjectRequest request = CreateProjectRequest.builder()
                .groupId("com.test")
                .artifactId("test-app")
                .version("1.0.0-SNAPSHOT")
                .build();

        assertThatThrownBy(() -> service.generateProject(request))
                .isInstanceOf(ProjectCreationException.class);
    }

    @Test
    void shouldThrowWhenArchetypeNotInstalled() {
        // Uses a non-existent archetype to trigger failure
        AppProperties props = new AppProperties();
        props.getArchetype().setGroupId("com.nonexistent");
        props.getArchetype().setArtifactId("nonexistent-archetype");
        props.getArchetype().setVersion("0.0.1");

        MavenService service = new MavenService(props);

        CreateProjectRequest request = CreateProjectRequest.builder()
                .groupId("com.test")
                .artifactId("test-app")
                .version("1.0.0-SNAPSHOT")
                .build();

        assertThatThrownBy(() -> service.generateProject(request))
                .isInstanceOf(ProjectCreationException.class);
    }
}

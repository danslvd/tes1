package com.demo1.archetypeapi.service;

import com.demo1.archetypeapi.dto.CreateProjectRequest;
import com.demo1.archetypeapi.dto.CreateProjectResponse;
import com.demo1.archetypeapi.exception.ProjectCreationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectService {

    private final MavenService mavenService;
    private final GitHubService gitHubService;

    public CreateProjectResponse createProject(CreateProjectRequest request) {
        Path projectDir = null;
        try {
            // 1. Generate project from archetype
            projectDir = mavenService.generateProject(request);

            // 2. Create GitHub repo and push
            String description = "Spring Batch project generated from archetype - " + request.getGroupId() + ":" + request.getArtifactId();
            String repoUrl = gitHubService.createAndPush(projectDir, request.getArtifactId(), description);

            // 3. Build response
            return CreateProjectResponse.builder()
                    .repositoryUrl(repoUrl)
                    .artifactId(request.getArtifactId())
                    .status("CREATED")
                    .build();

        } finally {
            // Always clean up temp directory
            if (projectDir != null) {
                cleanup(projectDir.getParent()); // clean the temp root, not just the project subdir
            }
        }
    }

    private void cleanup(Path directory) {
        if (directory == null || !Files.exists(directory)) {
            return;
        }
        try (Stream<Path> walk = Files.walk(directory)) {
            walk.sorted(Comparator.reverseOrder())
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException e) {
                            log.warn("Failed to delete temp file: {}", path, e);
                        }
                    });
            log.debug("Cleaned up temp directory: {}", directory);
        } catch (IOException e) {
            log.warn("Failed to clean up temp directory: {}", directory, e);
        }
    }
}

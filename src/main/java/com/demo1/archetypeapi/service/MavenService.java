package com.demo1.archetypeapi.service;

import com.demo1.archetypeapi.config.AppProperties;
import com.demo1.archetypeapi.dto.CreateProjectRequest;
import com.demo1.archetypeapi.exception.ProjectCreationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class MavenService {

    private static final long TIMEOUT_SECONDS = 120;
    private final AppProperties appProperties;

    /**
     * Generates a project from the Maven archetype into a temp directory.
     *
     * @return the path to the generated project directory (e.g.,
     *         /tmp/xyz/artifactId)
     */
    public Path generateProject(CreateProjectRequest request) {
        Path workDir;
        try {
            workDir = Files.createTempDirectory("archetype-gen-");
        } catch (IOException e) {
            throw new ProjectCreationException("Failed to create temp directory", e);
        }

        List<String> command = buildCommand(request);
        log.info("Generating project in {}: {}", workDir, String.join(" ", command));

        try {
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.directory(workDir.toFile());
            pb.redirectErrorStream(true);

            Process process = pb.start();
            String output = captureOutput(process);

            boolean finished = process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                throw new ProjectCreationException(
                        "Maven archetype generation timed out after " + TIMEOUT_SECONDS + "s");
            }

            int exitCode = process.exitValue();
            if (exitCode != 0) {
                log.error("Maven output:\n{}", output);
                throw new ProjectCreationException("Maven archetype:generate failed with exit code " + exitCode);
            }

            Path projectDir = workDir.resolve(request.getArtifactId());
            if (!Files.isDirectory(projectDir)) {
                throw new ProjectCreationException("Generated project directory not found: " + projectDir);
            }

            log.info("Project generated successfully at {}", projectDir);
            return projectDir;

        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            throw new ProjectCreationException("Failed to execute Maven archetype:generate", e);
        }
    }

    private List<String> buildCommand(CreateProjectRequest request) {
        AppProperties.Archetype archetype = appProperties.getArchetype();
        // AppProperties.Archetype.Defaults defaults = archetype.getDefaults();

        String version = request.getVersion() != null ? request.getVersion() : "1.0.0-SNAPSHOT";
        String packageName = request.getGroupId();

        List<String> cmd = new ArrayList<>();
        if (isWindows()) {
            cmd.add("cmd");
            cmd.add("/c");
        }
        cmd.add(resolveMavenExecutable());
        cmd.add("archetype:generate");
        cmd.add("-B"); // batch mode (non-interactive)
        cmd.add("-DarchetypeGroupId=" + archetype.getGroupId());
        cmd.add("-DarchetypeArtifactId=" + archetype.getArtifactId());
        cmd.add("-DarchetypeVersion=" + archetype.getVersion());
        cmd.add("-DgroupId=" + request.getGroupId());
        cmd.add("-DartifactId=" + request.getArtifactId());
        cmd.add("-Dversion=" + version);
        cmd.add("-Dpackage=" + packageName);
        // cmd.add("-DjavaVersion=" + defaults.getJavaVersion());
        // cmd.add("-DspringBootVersion=" + defaults.getSpringBootVersion());
        // cmd.add("-DspringCloudVersion=" + defaults.getSpringCloudVersion());
        return cmd;
    }

    private boolean isWindows() {
        return System.getProperty("os.name").toLowerCase().contains("win");
    }

    private String resolveMavenExecutable() {
        String mavenHome = appProperties.getMavenHome();
        if (mavenHome != null && !mavenHome.isBlank()) {
            return getMvnExecutable(mavenHome);
        } else {
            throw new ProjectCreationException(
                    "Maven home is not configured. Please set 'app.mavenHome' property to the path of your Maven installation.");
        }
    }

    private String getMvnExecutable(String mavenHome) {
        if (isWindows()) {
            return mavenHome + File.separator + "bin" + File.separator + "mvn.cmd";
        } else {
            return mavenHome + File.separator + "bin" + File.separator + "mvn";
        }
    }

    private String captureOutput(Process process) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append(System.lineSeparator());
                log.debug("[maven] {}", line);
            }
        }
        return sb.toString();
    }
}

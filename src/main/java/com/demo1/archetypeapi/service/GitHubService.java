package com.demo1.archetypeapi.service;

import com.demo1.archetypeapi.config.AppProperties;
import com.demo1.archetypeapi.exception.ProjectCreationException;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.transport.CredentialsProvider;
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.nio.file.Path;
import java.util.Map;

@Slf4j
@Service
public class GitHubService {

    private final AppProperties appProperties;
    private final RestClient restClient;

    public GitHubService(AppProperties appProperties) {
        this.appProperties = appProperties;
        this.restClient = RestClient.builder()
                .baseUrl(appProperties.getGithub().getApiUrl())
                .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.github+json")
                .defaultHeader("X-GitHub-Api-Version", "2022-11-28")
                .build();
    }

    /**
     * Creates a GitHub repository and pushes the generated project to it.
     *
     * @param projectDir  the local directory containing the generated project
     * @param repoName    the repository name (typically the artifactId)
     * @param description optional description for the repo
     * @return the HTML URL of the created repository
     */
    public String createAndPush(Path projectDir, String repoName, String description) {
        String token = appProperties.getGithub().getToken();
        if (token == null || token.isBlank()) {
            throw new ProjectCreationException("GitHub token is not configured");
        }

        String repoUrl = createRepository(repoName, description, token);
        pushToRepository(projectDir, repoUrl, token);

        return repoUrl;
    }

    private String createRepository(String repoName, String description, String token) {
        String org = appProperties.getGithub().getOrganization();
        String endpoint = (org != null && !org.isBlank())
                ? "/orgs/" + org + "/repos"
                : "/user/repos";

        Map<String, Object> body = Map.of(
                "name", repoName,
                "description", description != null ? description : "",
                "private", false,
                "auto_init", false
        );

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restClient.post()
                    .uri(endpoint)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(Map.class);

            if (response == null || !response.containsKey("html_url")) {
                throw new ProjectCreationException("GitHub API returned unexpected response");
            }

            String htmlUrl = (String) response.get("html_url");
            log.info("GitHub repository created: {}", htmlUrl);
            return htmlUrl;

        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.UNPROCESSABLE_ENTITY) {
                throw new ProjectCreationException("Repository '" + repoName + "' already exists on GitHub", e);
            }
            throw new ProjectCreationException("GitHub API error: " + e.getStatusCode() + " - " + e.getResponseBodyAsString(), e);
        }
    }

    private void pushToRepository(Path projectDir, String repoHtmlUrl, String token) {
        // Convert HTML URL to HTTPS clone URL
        String cloneUrl = repoHtmlUrl + ".git";

        CredentialsProvider credentials = new UsernamePasswordCredentialsProvider(token, "");

        try (Git git = Git.init().setDirectory(projectDir.toFile()).setInitialBranch("main").call()) {
            git.add().addFilepattern(".").call();
            git.commit()
                    .setMessage("Initial commit from archetype")
                    .setAuthor("archetype-api", "archetype-api@noreply.github.com")
                    .call();

            git.remoteAdd()
                    .setName("origin")
                    .setUri(new org.eclipse.jgit.transport.URIish(cloneUrl))
                    .call();

            git.push()
                    .setRemote("origin")
                    .setCredentialsProvider(credentials)
                    .setPushAll()
                    .call();

            log.info("Code pushed to {}", cloneUrl);

        } catch (GitAPIException e) {
            throw new ProjectCreationException("Failed to push to GitHub: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new ProjectCreationException("Git operation failed: " + e.getMessage(), e);
        }
    }
}

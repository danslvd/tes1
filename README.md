# Archetype API

REST API that generates Spring Batch projects from a Maven archetype and pushes them to GitHub.

## Prerequisites

1. **Java 17+** installed
2. **Maven** installed and on PATH
3. **Spring Batch Archetype** installed in the local Maven repository:
   ```bash
   cd spring-batch-archetype
   mvn clean install
   ```
4. **GitHub Personal Access Token** with `repo` scope

## Configuration

Set the following environment variables:

| Variable              | Required | Description                                         |
|-----------------------|----------|-----------------------------------------------------|
| `GITHUB_TOKEN`        | Yes      | GitHub PAT with `repo` scope                        |
| `API_KEY`             | Yes      | API key for authenticating requests                 |
| `GITHUB_ORGANIZATION` | No       | GitHub org to create repos under (default: user)    |
| `MAVEN_HOME`          | No       | Path to Maven executable (default: `mvn` on PATH)  |

## Run

```bash
cd archetype-api
mvn spring-boot:run
```

The API starts on port **8085**.

## API Usage

### Create a new project

```bash
curl -X POST http://localhost:8085/api/v1/projects \
  -H "Content-Type: application/json" \
  -H "X-API-Key: your-api-key" \
  -d '{
    "groupId": "com.myorg.batch",
    "artifactId": "my-batch-project",
    "version": "1.0.0-SNAPSHOT"
  }'
```

#### Request body

| Field        | Required | Default           | Description                          |
|--------------|----------|-------------------|--------------------------------------|
| `groupId`    | Yes      | —                 | Maven group ID for the new project   |
| `artifactId` | Yes      | —                 | Maven artifact ID / repo name        |
| `version`    | No       | `1.0.0-SNAPSHOT`  | Project version                      |

#### Success response (201 Created)

```json
{
  "repositoryUrl": "https://github.com/your-org/my-batch-project",
  "artifactId": "my-batch-project",
  "status": "CREATED"
}
```

#### Error responses

| Status | Reason                                  |
|--------|-----------------------------------------|
| 400    | Validation error (missing/invalid fields) |
| 401    | Missing or invalid API key              |
| 409    | GitHub repository already exists        |
| 500    | Maven generation or Git push failed     |
| 502    | GitHub API error                        |

## Archetype Defaults

The following archetype properties are applied automatically and can be changed in `application.yml`:

| Property             | Default Value   |
|----------------------|-----------------|
| `javaVersion`        | `17`            |
| `springBootVersion`  | `3.5.0`         |
| `springCloudVersion` | `2025.0.0`      |
| `package`            | same as groupId |

## Test

```bash
mvn test
```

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


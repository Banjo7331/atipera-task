# Atipera Task – GitHub Repositories API

A small HTTP service that proxies the public GitHub REST API and lists
non-fork repositories of a given user together with their branches and the
latest commit SHA of each branch.

## Stack

- Java 25
- Spring Boot 4
- Gradle (Kotlin DSL)
- WireMock for integration tests

## Requirements

- JDK 25 available on the `PATH` (or pointed at by `JAVA_HOME`)

The Gradle wrapper is committed to the repository, so no local Gradle
installation is required.

## Running the tests

```bash
./gradlew test
```

On Windows use `gradlew.bat` instead of `./gradlew`.

## Running the application

```bash
./gradlew bootRun
```

The service starts on `http://localhost:8080`.

## API

### List non-fork repositories

```
GET /api/v1/users/{username}/repositories
```

Successful response (`200 OK`):

```json
[
  {
    "repositoryName": "hello-world",
    "ownerLogin": "octocat",
    "branches": [
      { "name": "main", "lastCommitSha": "abc123" },
      { "name": "dev",  "lastCommitSha": "def456" }
    ]
  }
]
```

### User not found

When the GitHub user does not exist the service responds with `404 Not Found`:

```json
{
  "status": 404,
  "message": "GitHub user 'ghost-user' was not found"
}
```

## Trying it out

With the application running, the following requests can be used to verify the
two acceptance criteria:

```bash
curl http://localhost:8080/api/v1/users/octocat/repositories
```

```bash
curl -i http://localhost:8080/api/v1/users/this-user-does-not-exist-xyz-123/repositories
```

## Configuration

| Property          | Default                  | Description                          |
|-------------------|--------------------------|--------------------------------------|
| `server.port`     | `8080`                   | HTTP port the service listens on     |
| `github.base-url` | `https://api.github.com` | Base URL of the backing GitHub API   |

## Project structure

All production classes live in a single package `com.atipera.task`.
The architecture is intentionally flat: `Controller` -> `Service` -> `Client`.

Two kinds of models are kept:

- business models (`GithubRepository`, `GithubBranch`) returned by the API
- DTOs (`GithubRepositoryDto`, `GithubBranchDto`) mapped from the GitHub API

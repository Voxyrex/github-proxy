# GitHub Proxy

A Spring Boot REST API that acts as a proxy for [GitHub REST API v3](https://developer.github.com/v3), exposing user repository information in a simplified format.

## Tech Stack

- **Java 25**
- **Spring Boot 4**
- **Gradle** (Kotlin DSL)
- **WireMock** (integration tests)
## Running

```bash
./gradlew bootRun
```

The application starts at `http://localhost:8080`.

## API

### List user repositories

```
GET /api/users/{username}/repositories
```

Returns all non-fork repositories for the given GitHub user. For each repository the response includes the repository name, owner login, and a list of branches with the last commit SHA.

**Response `200 OK`:**

```json
[
  {
    "repositoryName": "repository-name",
    "ownerLogin": "user-name",
    "branches": [
      {
        "name": "main",
        "lastCommitSha": "abc123"
      }
    ]
  }
]
```

**Response `404 Not Found`** (user does not exist):

```json
{
  "status": 404,
  "message": "GitHub user 'user-name' not found"
}
```

## Testing

```bash
./gradlew test
```

The project contains only integration tests with no mocks. [WireMock](https://wiremock.org/) is used to emulate the GitHub API.

Covered scenarios:
- User with repositories including forks — only non-forks are returned
- User with no repositories — empty list is returned
- Non-existing user — 404 response with error details
## Configuration

| Property | Description | Default |
|---|---|---|
| `github.api.base-url` | GitHub API base URL | `https://api.github.com` |
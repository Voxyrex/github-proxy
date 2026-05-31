package com.voxyrex.githubproxy;

import com.github.tomakehurst.wiremock.client.WireMock;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.wiremock.spring.EnableWireMock;

import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EnableWireMock
@AutoConfigureTestRestTemplate
class GithubProxyIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void shouldReturnOnlyNonForkRepositoriesWithBranches() {
        stubFor(get(urlEqualTo("/users/test-user/repos"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                [
                                  {
                                    "name": "test-repo",
                                    "owner": { "login": "test-user" },
                                    "fork": false
                                  },
                                  {
                                    "name": "forked-repo",
                                    "owner": { "login": "test-user" },
                                    "fork": true
                                  }
                                ]
                                """)));

        stubFor(get(urlEqualTo("/repos/test-user/test-repo/branches"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                [
                                  {
                                    "name": "main",
                                    "commit": { "sha": "abc123" }
                                  },
                                  {
                                    "name": "feature",
                                    "commit": { "sha": "abc135" }
                                  }
                                ]
                                """)));

        var response = restTemplate.exchange(
                "/api/users/test-user/repositories",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Repository>>() {}
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(1);

        var repo = response.getBody().getFirst();
        assertThat(repo.repositoryName()).isEqualTo("test-repo");
        assertThat(repo.ownerLogin()).isEqualTo("test-user");
        assertThat(repo.branches()).hasSize(2);
        assertThat(repo.branches().getFirst().name()).isEqualTo("main");
        assertThat(repo.branches().getFirst().lastCommitSha()).isEqualTo("abc123");
        assertThat(repo.branches().getLast().name()).isEqualTo("feature");
        assertThat(repo.branches().getLast().lastCommitSha()).isEqualTo("abc135");

        WireMock.verify(0, getRequestedFor(urlEqualTo("/repos/test-user/forked-repo/branches")));
    }

    @Test
    void shouldReturn404WithErrorBodyForNonExistingUser() {
        stubFor(get(urlEqualTo("/users/unknown-user/repos"))
                .willReturn(aResponse()
                        .withStatus(404)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                { "message": "Not Found" }
                                """)));

        var response = restTemplate.getForEntity(
                "/api/users/unknown-user/repositories",
                ErrorResponse.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(404);
        assertThat(response.getBody().message()).contains("unknown-user");
    }
}

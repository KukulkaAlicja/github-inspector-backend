package com.example.githubinspectorbackend.backend;

import com.example.githubinspectorbackend.backend.domain.BranchInfo;
import com.example.githubinspectorbackend.backend.domain.RepoResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GithubApiIntegrationTest {

    @LocalServerPort
    int port;

    @Autowired
    TestRestTemplate rest;

    @Test
    void shouldReturnNonForkReposWithBranchesAndShasForExistingUser() {
        // given
        String username = "octocat";
        String url = "http://localhost:" + port + "/api/users/" + username + "/repos";

        // when
        ResponseEntity<RepoResponse[]> response =
                rest.getForEntity(url, RepoResponse[].class);

        // then
        assertThat(response.getStatusCode())
                .withFailMessage("Unexpected status: %s, body: %s",
                        response.getStatusCode(), response.getBody())
                .isEqualTo(HttpStatus.OK);

        RepoResponse[] repos = response.getBody();
        assertThat(repos).isNotNull();
        assertThat(repos.length).isGreaterThan(0);

        for (RepoResponse repo : repos) {
            assertThat(repo.getRepositoryName()).isNotBlank();
            assertThat(repo.getOwnerLogin()).isEqualToIgnoringCase(username);

            assertThat(repo.getBranches()).isNotNull();
            assertThat(repo.getBranches().size()).isGreaterThan(0);

            for (BranchInfo b : repo.getBranches()) {
                assertThat(b.getName()).isNotBlank();
                assertThat(b.getLastCommitSha()).isNotBlank();
            }
        }
    }
}

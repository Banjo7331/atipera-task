package com.atipera.task;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
class GithubClient {

    private static final String USER_REPOS_URI = "/users/{username}/repos";
    private static final String BRANCHES_URI = "/repos/{owner}/{repo}/branches";
    private static final ParameterizedTypeReference<List<GithubRepositoryDto>> REPOSITORY_LIST_TYPE = new ParameterizedTypeReference<>() {};
    private static final ParameterizedTypeReference<List<GithubBranchDto>> BRANCH_LIST_TYPE = new ParameterizedTypeReference<>() {};

    private final RestClient restClient;

    GithubClient(@Value("${github.base-url}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    List<GithubRepositoryDto> listUserRepositories(String username) {
        try {
            return restClient.get()
                    .uri(USER_REPOS_URI, username)
                    .retrieve()
                    .body(REPOSITORY_LIST_TYPE);
        } catch (HttpClientErrorException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new GithubUserNotFoundException(username);
            }
            throw ex;
        }
    }

    List<GithubBranchDto> listRepositoryBranches(String owner, String repository) {
        return restClient.get()
                .uri(BRANCHES_URI, owner, repository)
                .retrieve()
                .body(BRANCH_LIST_TYPE);
    }
}

package com.atipera.task;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
class GithubService {

    private final GithubClient githubClient;

    GithubService(GithubClient githubClient) {
        this.githubClient = githubClient;
    }

    List<GithubRepository> listNonForkRepositories(String username) {
        return githubClient.listUserRepositories(username).stream()
                .filter(repo -> !repo.fork())
                .map(this::toGithubRepository)
                .toList();
    }

    private GithubRepository toGithubRepository(GithubRepositoryDto dto) {
        var branches = githubClient.listRepositoryBranches(dto.owner().login(), dto.name()).stream()
                .map(branch -> new GithubBranch(branch.name(), branch.commit().sha()))
                .toList();
        return new GithubRepository(dto.name(), dto.owner().login(), branches);
    }
}

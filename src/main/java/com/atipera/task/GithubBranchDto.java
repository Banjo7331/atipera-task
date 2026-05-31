package com.atipera.task;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
record GithubBranchDto(String name, GithubCommitDto commit) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    record GithubCommitDto(String sha) {
    }
}

package com.atipera.task;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
record GithubRepositoryDto(String name, GithubOwnerDto owner, boolean fork) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    record GithubOwnerDto(String login) {
    }
}

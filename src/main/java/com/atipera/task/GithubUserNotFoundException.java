package com.atipera.task;

final class GithubUserNotFoundException extends RuntimeException {

    GithubUserNotFoundException(String username) {
        super("GitHub user '" + username + "' was not found");
    }
}

package com.voxyrex.githubproxy;

final class UserNotFoundException extends RuntimeException {

    UserNotFoundException(String username) {
        super("GitHub user '%s' not found".formatted(username));
    }
}

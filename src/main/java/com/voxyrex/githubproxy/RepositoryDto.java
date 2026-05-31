package com.voxyrex.githubproxy;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
record RepositoryDto(
        String name,
        boolean fork,
        OwnerDto owner
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    record OwnerDto(String login) {}
}

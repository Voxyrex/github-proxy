package com.voxyrex.githubproxy;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
record BranchDto(
        String name,
        CommitDto commit
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    record CommitDto(String sha) {}
}

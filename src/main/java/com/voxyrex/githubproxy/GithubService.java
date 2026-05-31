package com.voxyrex.githubproxy;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
final class GithubService {

    private final GithubClient githubClient;

    GithubService(GithubClient githubClient) {
        this.githubClient = githubClient;
    }

    List<Repository> listNonForkRepositories(String username) {
        return githubClient.fetchRepositories(username).stream()
                .filter(repo -> !repo.fork())
                .map(repo -> {
                    List<Branch> branches = githubClient.fetchBranches(username, repo.name()).stream()
                            .map(b -> new Branch(b.name(), b.commit().sha()))
                            .toList();
                    return new Repository(repo.name(), repo.owner().login(), branches);
                })
                .toList();
    }
}

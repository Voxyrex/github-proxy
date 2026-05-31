package com.voxyrex.githubproxy;

import java.util.List;

record Repository(String repositoryName, String ownerLogin, List<Branch> branches) {}

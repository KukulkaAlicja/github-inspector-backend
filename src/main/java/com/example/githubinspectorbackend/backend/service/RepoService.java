package com.example.githubinspectorbackend.backend.service;

import com.example.githubinspectorbackend.backend.domain.BranchInfo;
import com.example.githubinspectorbackend.backend.domain.RepoResponse;
import com.example.githubinspectorbackend.backend.github.GithubClient;
import com.example.githubinspectorbackend.backend.github.GhBranch;
import com.example.githubinspectorbackend.backend.github.GhRepo;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class RepoService {

    private final GithubClient githubClient;

    public RepoService(GithubClient githubClient) {
        this.githubClient = githubClient;
    }

    public List<RepoResponse> listUserReposWithBranches(String username) {
        List<GhRepo> repos = githubClient.listUserRepos(username);

        List<GhRepo> nonForks = new ArrayList<>();
        for (GhRepo r : repos) {
            if (r != null && !r.isFork()) {
                nonForks.add(r);
            }
        }

        List<RepoResponse> result = new ArrayList<>();
        for (GhRepo r : nonForks) {
            String repoName = r.getName();
            String ownerLogin = (r.getOwner() != null) ? r.getOwner().getLogin() : null;

            List<GhBranch> ghBranches = githubClient.listRepoBranches(ownerLogin, repoName);

            List<BranchInfo> branches = new ArrayList<>();
            for (GhBranch b : ghBranches) {
                if (b == null) continue;
                String branchName = b.getName();
                String sha = (b.getCommit() != null) ? b.getCommit().getSha() : null;
                branches.add(new BranchInfo(branchName, sha));
            }

            result.add(new RepoResponse(repoName, ownerLogin, branches));
        }

        return result;
    }
}

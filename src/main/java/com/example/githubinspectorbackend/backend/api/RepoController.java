package com.example.githubinspectorbackend.backend.api;

import com.example.githubinspectorbackend.backend.domain.RepoResponse;
import com.example.githubinspectorbackend.backend.service.RepoService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class RepoController {

    private final RepoService repoService;

    public RepoController(RepoService repoService) {
        this.repoService = repoService;
    }

    @GetMapping("/{username}/repos")
    public List<RepoResponse> listRepos(@PathVariable String username) {
        return repoService.listUserReposWithBranches(username);
    }

    @GetMapping("/health")
    public String health() {
        return "OK";
    }
}

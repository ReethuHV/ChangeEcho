
package com.changeecho.controller;

import org.springframework.web.bind.annotation.*;
import com.changeecho.service.GitHubService;

@RestController
@RequestMapping("/api/github")
public class GitHubController {

    private final GitHubService gitHubService;

    public GitHubController(GitHubService gitHubService) {
        this.gitHubService = gitHubService;
    }

    @GetMapping("/{owner}/{repo}")
    public String getRepository(
            @PathVariable String owner,
            @PathVariable String repo) {
        return gitHubService.getRepository(owner, repo);
    }

    @GetMapping("/{owner}/{repo}/files")
    public String getRepositoryFiles(
            @PathVariable String owner,
            @PathVariable String repo) {
        return gitHubService.getRepositoryFiles(owner, repo);
    }

    @GetMapping("/{owner}/{repo}/file")
    public String getFileContent(
            @PathVariable String owner,
            @PathVariable String repo,
            @RequestParam String path) {
        return gitHubService.getFileContent(owner, repo, path);
    }
}

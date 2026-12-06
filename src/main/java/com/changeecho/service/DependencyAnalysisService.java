package com.changeecho.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.changeecho.analysis.JavaDependencyAnalyzer;

@Service
public class DependencyAnalysisService {

    private final GitHubService gitHubService;
    private final JavaDependencyAnalyzer analyzer;

    public DependencyAnalysisService(GitHubService gitHubService) {
        this.gitHubService = gitHubService;
        this.analyzer = new JavaDependencyAnalyzer();
    }

    public List<String> analyzeFile(
            String owner, String repo, String path) {

        String sourceCode =
                gitHubService.getFileContent(owner, repo, path);

        return analyzer.findDependencies(sourceCode);
    }
}
package com.changeecho.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.changeecho.service.DependencyAnalysisService;

@RestController
@RequestMapping("/api/analysis")
public class DependencyAnalysisController {

    private final DependencyAnalysisService analysisService;

    public DependencyAnalysisController(
            DependencyAnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @GetMapping("/dependencies")
    public List<String> analyzeDependencies(
            @RequestParam String owner,
            @RequestParam String repo,
            @RequestParam String path) {

        return analysisService.analyzeFile(owner, repo, path);
    }
}
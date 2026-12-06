package com.changeecho.controller;
import com.changeecho.model.ImpactAnalysisResult;

import org.springframework.web.bind.annotation.*;

import com.changeecho.service.ImpactAnalysisService;

@RestController
@RequestMapping("/api/impact")
public class ImpactAnalysisController {

    private final ImpactAnalysisService impactAnalysisService;

    public ImpactAnalysisController(
            ImpactAnalysisService impactAnalysisService) {
        this.impactAnalysisService = impactAnalysisService;
    }

    @GetMapping("/analyze")
    public ImpactAnalysisResult analyzeImpact(
            @RequestParam String owner,
            @RequestParam String repo,
            @RequestParam String changedFile) {

        return impactAnalysisService.findAffectedFiles(
                owner, repo, changedFile);
    }
}
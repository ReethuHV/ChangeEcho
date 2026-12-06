package com.changeecho.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.changeecho.graph.DependencyGraph;
import com.changeecho.service.DependencyGraphService;

@RestController
@RequestMapping("/api/graph")
public class DependencyGraphController {

    private final DependencyGraphService graphService;

    public DependencyGraphController(
            DependencyGraphService graphService) {
        this.graphService = graphService;
    }

    @GetMapping("/dependencies")
    public List<DependencyGraph> getDependencyGraph(
            @RequestParam String owner,
            @RequestParam String repo) {

        return graphService.buildGraph(owner, repo);
    }
}
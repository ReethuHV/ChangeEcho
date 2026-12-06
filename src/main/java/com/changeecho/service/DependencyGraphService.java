package com.changeecho.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import com.changeecho.analysis.DependencyMapper;
import com.changeecho.analysis.JavaDependencyAnalyzer;
import com.changeecho.graph.DependencyGraph;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class DependencyGraphService {

    private final GitHubService gitHubService;
    private final JavaDependencyAnalyzer analyzer;
    private final DependencyMapper dependencyMapper;

    public DependencyGraphService(
            GitHubService gitHubService,
            DependencyMapper dependencyMapper) {

        this.gitHubService = gitHubService;
        this.dependencyMapper = dependencyMapper;
        this.analyzer = new JavaDependencyAnalyzer();
    }

    public List<DependencyGraph> buildGraph(
            String owner, String repo) {

        List<DependencyGraph> graph = new ArrayList<>();

        try {
            String tree = gitHubService.getRepositoryFiles(owner, repo);

            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(tree);

            Map<String, String> classToFile = new HashMap<>();
            Map<String, String> fileContents = new LinkedHashMap<>();

            // First pass: map Java classes to file paths
            for (JsonNode file : root.get("tree")) {

                String path = file.get("path").asText();

                if (path.endsWith(".java")) {

                    String sourceCode =
                            gitHubService.getFileContent(owner, repo, path);

                    fileContents.put(path, sourceCode);

                    Matcher packageMatcher = Pattern.compile(
                            "(?m)^\\s*package\\s+([\\w.]+)\\s*;"
                    ).matcher(sourceCode);

                    Matcher classMatcher = Pattern.compile(
                            "\\b(?:class|interface|enum|record)\\s+(\\w+)"
                    ).matcher(sourceCode);

                    if (classMatcher.find()) {

                        String className = classMatcher.group(1);
                        String fullClassName = className;

                        if (packageMatcher.find()) {
                            fullClassName =
                                    packageMatcher.group(1) + "." + className;
                        }

                        dependencyMapper.mapClassToFile(
                                classToFile, fullClassName, path);
                    }
                }
            }

            // Second pass: find internal dependencies
            for (Map.Entry<String, String> entry :
                    fileContents.entrySet()) {

                String path = entry.getKey();
                String sourceCode = entry.getValue();

                List<String> imports =
                        analyzer.findDependencies(sourceCode);

                DependencyGraph node = new DependencyGraph(path);

                for (String importedClass : imports) {

                    String dependencyPath =
                            dependencyMapper.findFilePath(
                                    classToFile, importedClass);

                    if (dependencyPath != null
                            && !dependencyPath.equals(path)) {

                        node.addDependency(dependencyPath);
                    }
                }

                graph.add(node);
            }

        } catch (Exception e) {

            throw new RuntimeException(
                    "Unable to build dependency graph", e);
        }

        return graph;
    }
}
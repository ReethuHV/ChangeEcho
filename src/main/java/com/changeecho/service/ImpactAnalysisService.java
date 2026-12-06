
package com.changeecho.service;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import com.changeecho.analysis.RiskAnalyzer;
import org.springframework.stereotype.Service;

import com.changeecho.analysis.JavaDependencyAnalyzer;
import com.changeecho.model.ImpactAnalysisResult;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class ImpactAnalysisService {

    private final GitHubService gitHubService;
    private final JavaDependencyAnalyzer analyzer;
    private final RiskAnalyzer riskAnalyzer = new RiskAnalyzer();

    public ImpactAnalysisService(GitHubService gitHubService) {
        this.gitHubService = gitHubService;
        this.analyzer = new JavaDependencyAnalyzer();
    }

    public ImpactAnalysisResult findAffectedFiles(
            String owner, String repo, String changedFile) {

        Set<String> affectedFiles = new HashSet<>();
        Queue<String> classQueue = new ArrayDeque<>();
        Set<String> checkedClasses = new HashSet<>();

        try {
            String tree = gitHubService.getRepositoryFiles(owner, repo);

            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(tree);

            String changedClassName = getClassName(changedFile);

            classQueue.add(changedClassName);

            while (!classQueue.isEmpty()) {

                String currentClass = classQueue.poll();

                if (!checkedClasses.add(currentClass)) {
                    continue;
                }

                for (JsonNode file : root.get("tree")) {

                    String path = file.get("path").asText();

                    if (!path.endsWith(".java")
                            || path.equals(changedFile)
                            || affectedFiles.contains(path)) {
                        continue;
                    }

                    String sourceCode =
                            gitHubService.getFileContent(owner, repo, path);

                    List<String> dependencies =
                            analyzer.findDependencies(sourceCode);

                    for (String dependency : dependencies) {

                        if (dependency.endsWith("." + currentClass)) {

                            affectedFiles.add(path);

                            String affectedClass = getClassName(path);

                            classQueue.add(affectedClass);

                            break;
                        }
                    }
                }
            }

        } catch (Exception e) {
            throw new RuntimeException(
                    "Impact analysis failed", e);
        }

        List<String> resultFiles =
                new ArrayList<>(affectedFiles);

        String risk =
                riskAnalyzer.calculateRisk(resultFiles.size());

        return new ImpactAnalysisResult(
                changedFile, resultFiles, risk);
    }

    private String getClassName(String filePath) {

        String fileName = filePath.substring(
                filePath.lastIndexOf("/") + 1);

        return fileName.substring(0, fileName.lastIndexOf("."));
    }
}

package com.changeecho.graph;

import java.util.ArrayList;
import java.util.List;

public class DependencyGraph {

    private String fileName;
    private List<String> dependencies;

    public DependencyGraph() {
        dependencies = new ArrayList<>();
    }

    public DependencyGraph(String fileName) {
        this.fileName = fileName;
        this.dependencies = new ArrayList<>();
    }

    public void addDependency(String dependency) {
        dependencies.add(dependency);
    }

    public String getFileName() {
        return fileName;
    }

    public List<String> getDependencies() {
        return dependencies;
    }
}
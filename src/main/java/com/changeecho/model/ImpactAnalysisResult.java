package com.changeecho.model;

import java.util.List;

public class ImpactAnalysisResult {

    private String changedFile;
    private List<String> affectedFiles;
    private String riskLevel;

    public ImpactAnalysisResult() {
    }

    public ImpactAnalysisResult(String changedFile,
                                List<String> affectedFiles,
                                String riskLevel) {
        this.changedFile = changedFile;
        this.affectedFiles = affectedFiles;
        this.riskLevel = riskLevel;
    }

    public String getChangedFile() {
        return changedFile;
    }

    public List<String> getAffectedFiles() {
        return affectedFiles;
    }

    public String getRiskLevel() {
        return riskLevel;
    }
}
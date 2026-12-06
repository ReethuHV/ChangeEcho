package com.changeecho.analysis;

public class RiskAnalyzer {

    public String calculateRisk(int affectedFiles) {

        if (affectedFiles >= 5) {
            return "HIGH";
        } 
        else if (affectedFiles >= 2) {
            return "MEDIUM";
        } 
        else {
            return "LOW";
        }
    }
}
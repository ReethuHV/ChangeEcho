package com.changeecho.analysis;

import java.util.Map;

import org.springframework.stereotype.Component;

@Component
public class DependencyMapper {

    public Map<String, String> mapClassToFile(
            Map<String, String> classToFile,
            String className,
            String filePath) {

        classToFile.put(className, filePath);

        return classToFile;
    }

    public String findFilePath(
            Map<String, String> classToFile,
            String importedClass) {

        return classToFile.get(importedClass);
    }
}
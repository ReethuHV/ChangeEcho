package com.changeecho.analysis;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class JavaDependencyAnalyzer {

    public List<String> findDependencies(String sourceCode) {

        List<String> dependencies = new ArrayList<>();

        Pattern pattern = Pattern.compile(
            "import\\s+(?:static\\s+)?([\\w.]+);"
        );

        Matcher matcher = pattern.matcher(sourceCode);

        while (matcher.find()) {
            dependencies.add(matcher.group(1));
        }

        return dependencies;
    }
}
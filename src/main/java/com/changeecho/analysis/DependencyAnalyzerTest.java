package com.changeecho.analysis;

import java.util.List;

public class DependencyAnalyzerTest {

    public static void main(String[] args) {

        String sourceCode =
                "import java.util.List;\n" +
                "import java.util.ArrayList;\n" +
                "import org.springframework.web.bind.annotation.RestController;\n";

        JavaDependencyAnalyzer analyzer =
                new JavaDependencyAnalyzer();

        List<String> dependencies =
                analyzer.findDependencies(sourceCode);

        System.out.println("Detected Dependencies:");

        for (String dependency : dependencies) {
            System.out.println(dependency);
        }
    }
}
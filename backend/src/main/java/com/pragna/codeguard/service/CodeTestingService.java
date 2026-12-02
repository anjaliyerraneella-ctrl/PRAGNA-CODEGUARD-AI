
package com.pragna.codeguard.service;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.ast.CompilationUnit;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class CodeTestingService {

    public List<String> testCode(String code) {

        List<String> issues = new ArrayList<>();

        if (code == null || code.trim().isEmpty()) {
            issues.add("Error: No Java source code provided.");
            return issues;
        }

        // 1. Check Java syntax
        JavaParser parser = new JavaParser(
            new ParserConfiguration()
        );

        ParseResult<CompilationUnit> result = parser.parse(code);

        if (!result.isSuccessful()) {
            issues.add("Syntax Error: Java code has parsing errors.");
        }

        // 2. Check possible NullPointerException
        Pattern nullPattern = Pattern.compile(
            "\\b(\\w+)\\s*=\\s*null\\s*;"
        );

        Matcher nullMatcher = nullPattern.matcher(code);

        while (nullMatcher.find()) {
            String variable = nullMatcher.group(1);

            Pattern usagePattern = Pattern.compile(
                "\\b" + Pattern.quote(variable)
                + "\\s*\\.\\s*(length|toString|charAt)\\s*\\("
            );

            if (usagePattern.matcher(code).find()
                    && !code.contains(variable + " != null")) {
                issues.add(
                    "Null Pointer Risk: Variable '" + variable
                    + "' may be null before calling a method."
                );
            }
        }
        // 3. Check division by zero
Pattern zeroVariablePattern = Pattern.compile(
    "\\b(\\w+)\\s*=\\s*0\\s*;"
);

Matcher zeroMatcher = zeroVariablePattern.matcher(code);

boolean divisionByZero = Pattern.compile(
    "[/%]\\s*0(?:\\.0+)?(?![\\d.])"
).matcher(code).find();

while (zeroMatcher.find()) {
    String variable = zeroMatcher.group(1);

    Pattern divisionPattern = Pattern.compile(
        "[/%]\\s*" + Pattern.quote(variable) + "\\b"
    );

    if (divisionPattern.matcher(code).find()) {
        divisionByZero = true;
    }
}

if (divisionByZero) {
    issues.add(
        "Arithmetic Risk: Possible division or remainder by zero."
    );
}

        
        // 4. Check empty catch blocks
        if (Pattern.compile(
                "catch\\s*\\([^)]*\\)\\s*\\{\\s*\\}"
            ).matcher(code).find()) {
            issues.add(
                "Empty Catch Risk: Empty catch block found. Handle the exception."
            );
        }

        // 5. Check possible array index issues
        if (Pattern.compile(
                "\\b\\w+\\s*\\[\\s*\\w+\\s*\\]"
            ).matcher(code).find()) {
            issues.add(
                "Array Risk: Verify array index is within valid bounds."
            );
        }

        // 6. Check production logging
        if (code.contains("System.out.println")) {
            issues.add(
                "Code Quality: Avoid System.out.println in production. "
                + "Consider using a logging framework."
            );
        }

        if (issues.isEmpty()) {
            issues.add(
                "No issues detected by the basic code checks."
            );
        }

        return issues;
    }
}

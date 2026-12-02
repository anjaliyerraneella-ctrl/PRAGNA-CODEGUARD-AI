
package com.pragna.codeguard.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import com.pragna.codeguard.service.CodeTestingService;

import java.util.*;

@RestController
@RequestMapping("/api/analysis")
@CrossOrigin(origins = "*")
public class AnalysisController {

    private final CodeTestingService codeTestingService =
        new CodeTestingService();

    @PostMapping("/analyze")
    public Map<String, Object> analyzeCode(
            @RequestBody Map<String, String> request) {

        String code = request.get("code");

        Map<String, Object> result = new HashMap<>();

        if (code == null || code.trim().isEmpty()) {
            result.put("status", "Error");
            result.put("message", "No code provided");
            return result;
        }

        // Run automated code checks
        List<String> automatedTests =
            codeTestingService.testCode(code);

        // Count detected bug risks
        int bugs = 0;

        for (String issue : automatedTests) {

            if (issue.startsWith("Syntax Error:")
                    || issue.startsWith("Null Pointer Risk:")
                    || issue.startsWith("Arithmetic Risk:")
                    || issue.startsWith("Array Risk:")
                    || issue.startsWith("Empty Catch Risk:")){
            bugs++;
            }
        }

        result.put("status", "Success");
        result.put("bugsDetected", bugs);
        result.put("message", "Code analysis completed");
        result.put("automatedTests", automatedTests);

        // Suggestions
        String suggestion =
            "No major issues detected. Keep your code clean.";

        if (bugs > 0) {
            suggestion =
                "Review the detected bug risks and fix them before running your program.";
        }

        if (code.contains("System.out.println")) {
            suggestion +=
                " Consider using a logging framework instead of System.out.println.";
        }

        result.put("suggestion", suggestion);

        // AI Analysis using Ollama
        try {
if (bugs == 0) {

    result.put(
        "aiAnalysis",
        "No bug risks detected by the backend checks. "
        + "Only code quality warnings, if any, are listed separately."
    );

} else {
            Map<String, Object> ollamaRequest =
                new HashMap<>();

            ollamaRequest.put(
                "model",
                "qwen2.5-coder:1.5b"
            );

            ollamaRequest.put(
    "prompt",
    "You are an expert Java code reviewer. "
    + "Follow the backend automated test results as the source of truth. "
    + "Never contradict the detected issues. "
    + "Backend detected bug count: " + bugs + ". "
    + "Automated test results: " + automatedTests + ". "
    + "Empty catch block detected: "
    + automatedTests.stream().anyMatch(issue -> issue.startsWith("Empty Catch Risk:")) + ". "
    + "If empty catch block detected is false, never mention an empty catch block. "
    + "Only describe issues actually detected by the backend. "
    + "If the bug count is greater than zero, explain every detected risk. "
    + "If Empty Catch Risk is detected, explain that an empty catch block silently ignores exceptions. "
    + "Do not say that the catch block executes when no exception occurs. "
    + "Do not add an unnecessary try-catch block as a fix for an empty catch block. "
    + "Recommend logging the exception or handling it appropriately. "
    + "Integer division 10 / 2 equals 5. It does not cause ArithmeticException. "
    + "Only report division by zero when the actual divisor is zero. "
    + "String name = null is valid Java syntax. "
    + "Calling name.length() when name is null causes NullPointerException. "
    + "Do not treat System.out.println alone as a runtime bug. "
    + "Give a short explanation and a relevant corrected code example. "
    + "Only explain issues explicitly listed in the automated test results. "
    + "Never invent an empty catch block if the source code has no catch block. "
    + "Do not report any issue that is not present in the automated test results. "
    + "Code Quality warnings are not bugs and must not be counted as bugs. "
    + "Do not add unrelated recommendations or imaginary code examples. "
    + "\n\nSource code:\n" + code
);
            ollamaRequest.put("stream", false);

            RestTemplate restTemplate =
                new RestTemplate();

            Map ollamaResponse =
                restTemplate.postForObject(
                    "http://localhost:11434/api/generate",
                    ollamaRequest,
                    Map.class
                );

            result.put(
                "aiAnalysis",
                ollamaResponse.get("response")
            );
        }
        } catch (Exception e) {

            result.put(
                "aiAnalysis",
                "Ollama AI is unavailable. Please check Ollama."
            );
        }

        return result;
    }
}

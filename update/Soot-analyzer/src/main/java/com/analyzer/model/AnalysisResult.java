package com.analyzer.model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class AnalysisResult {
    private MethodBoundary methodBoundary;
    private Set<Integer> inputLines;
    private List<Integer> allRelatedLines;


    private Map<Integer,Set<Integer>> parse_map;
    private Map<Integer, String> lineToCodeMap; // 行号到代码行的映射

    public AnalysisResult(MethodBoundary methodBoundary, Set<Integer> inputLines,
                          List<Integer> allRelatedLines, Map<Integer,Set<Integer>> parse_map, Map<Integer, String> lineToCodeMap) {
        this.methodBoundary = methodBoundary;
        this.inputLines = inputLines;
        this.allRelatedLines = allRelatedLines;
        this.parse_map = parse_map;
        this.lineToCodeMap = lineToCodeMap;
    }

    // Getters and setters
    public MethodBoundary getMethodBoundary() { return methodBoundary; }
    public void setMethodBoundary(MethodBoundary methodBoundary) { this.methodBoundary = methodBoundary; }

    public Set<Integer> getInputLines() { return inputLines; }
    public void setInputLines(Set<Integer> inputLines) { this.inputLines = inputLines; }

    public List<Integer> getAllRelatedLines() { return allRelatedLines; }
    public void setAllRelatedLines(List<Integer> allRelatedLines) { this.allRelatedLines = allRelatedLines; }

    public Map<Integer, Set<Integer>> getParse_map() {
        return parse_map;
    }

    public void setParse_map(Map<Integer, Set<Integer>> parse_map) {
        this.parse_map = parse_map;
    }

    public Map<Integer, String> getLineToCodeMap() { return lineToCodeMap; }
    public void setLineToCodeMap(Map<Integer, String> lineToCodeMap) { this.lineToCodeMap = lineToCodeMap; }

    @Override
    public String toString() {
        return String.format("AnalysisResult{\n" +
                        "  methodBoundary=%s,\n" +
                        "  inputLines=%s,\n" +
                        "  lineToCodeMap=%s\n" +
                        "}",
                methodBoundary, inputLines,
                allRelatedLines.size(), allRelatedLines,
                lineToCodeMap);
    }
}
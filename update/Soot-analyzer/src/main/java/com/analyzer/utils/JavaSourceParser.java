package com.analyzer.utils;

import com.analyzer.model.MethodBoundary;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


/**
 * Java源码解析工具类
 */
public class JavaSourceParser {
    private static final Logger logger = LoggerFactory.getLogger(JavaSourceParser.class);

    // 匹配方法定义的正则表达式
    private static final Pattern METHOD_PATTERN = Pattern.compile(
            "\\s*(public|private|protected|static|final|abstract|synchronized|native|strictfp|\\s)*" +
                    "\\s+([a-zA-Z_$][a-zA-Z0-9_$]*(?:<[^>]+>)?|void)\\s+" + // 返回类型
                    "([a-zA-Z_$][a-zA-Z0-9_$]*)\\s*\\(" // 方法名
    );

    // 匹配类定义的正则表达式
    private static final Pattern CLASS_PATTERN = Pattern.compile(
            "\\s*(public|private|protected|static|final|abstract|\\s)*\\s*class\\s+([a-zA-Z_$][a-zA-Z0-9_$]*)"
    );

    // 匹配包声明的正则表达式
    private static final Pattern PACKAGE_PATTERN = Pattern.compile("package\\s+([a-zA-Z_$][a-zA-Z0-9_$.]*);");

    /**
     * 查找包含指定行号的方法边界
     */
    public static MethodBoundary findMethodBoundary(String filePath, List<Integer> lineNumbers) throws IOException {
        File file = new File(filePath);
        if (!file.exists()) {
            throw new IOException("文件不存在: " + filePath);
        }

        List<String> lines = readLines(file);
        String packageName = extractPackageName(lines);
        String className = extractClassName(lines, packageName);
        List<JavaParserMethodSpliter.MethodBoundary> methodBoundaries = JavaParserMethodSpliter.analyzeFile(filePath);
        for (JavaParserMethodSpliter.MethodBoundary mb : methodBoundaries) {
            System.out.println("MethodSplit from JavaParser: " + mb);
//            System.out.println(mb.signature);
//            System.out.println(mb.startLine + " - " + mb.endLine);
        }


        // 找到包含所有行号的方法
        for (int targetLine : lineNumbers) {
//            MethodBoundary boundary = findMethodContainingLine(lines, targetLine, className);
            for (JavaParserMethodSpliter.MethodBoundary mb : methodBoundaries) {
                if (mb.startLine <= targetLine && targetLine <= mb.endLine) {
                    MethodBoundary boundary = new MethodBoundary(className,
                            mb.signature.substring(mb.signature.indexOf(":") + 7, mb.signature.indexOf("(")),
                            mb.signature,
                            mb.startLine,
                            mb.endLine);
//                    System.out.println("found method boundary: " + boundary);
                    // 验证该方法是否包含所有输入行号
                    boolean containsAll = true;
                    for (int line : lineNumbers) {
//                        System.out.println("Checking line " + line + " line content: " + lines.get(line - 1));
                        if (!boundary.containsLine(line)) {
                            containsAll = false;
                            break;
                        }
                    }
                    if (containsAll) {
                        return boundary;
                    }
                }
            }
        }

        throw new IllegalArgumentException("无法找到包含所有指定行号的方法");
    }


    private static List<String> readLines(File file) throws IOException {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        }
        return lines;
    }

    private static String extractPackageName(List<String> lines) {
        for (String line : lines) {
            Matcher matcher = PACKAGE_PATTERN.matcher(line);
            if (matcher.find()) {
                return matcher.group(1);
            }
        }
        return "";
    }

    /**
     * 提取类名（包含包路径）
     */
    private static String extractClassName(List<String> lines, String packageName) {
        for (String line : lines) {
            Matcher matcher = CLASS_PATTERN.matcher(line);
            if (matcher.find()) {
                String simpleClassName = matcher.group(2);
                return packageName.isEmpty() ? simpleClassName : packageName + "." + simpleClassName;
            }
        }
        throw new IllegalArgumentException("无法找到类定义");
    }

}
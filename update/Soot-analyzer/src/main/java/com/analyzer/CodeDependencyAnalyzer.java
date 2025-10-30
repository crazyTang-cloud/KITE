package com.analyzer;

import com.analyzer.model.AnalysisResult;
import com.analyzer.model.MethodBoundary;
import com.analyzer.utils.JavaSourceParser;
import com.analyzer.utils.SootLineSlicer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;


/**
 * 代码依赖分析器主程序
 */
public class CodeDependencyAnalyzer {
    private static final Logger logger = LoggerFactory.getLogger(CodeDependencyAnalyzer.class);

    public static void main(String[] args) {
        if (args.length != 4) {
            printUsage();
            System.exit(1);
        }

        String repoPath = args[0];
        String fileRelativePath = args[1];
        String lineNumbersStr = args[2];
        String outputJsonPath = args[3];
        String module_name = fileRelativePath.contains("/src/") ? fileRelativePath.substring(0, fileRelativePath.indexOf("/src/")) : ".";

        try {
            // 解析输入参数
            List<Integer> lineNumbers = parseLineNumbers(lineNumbersStr);
            String absoluteFilePath = buildAbsoluteFilePath(repoPath, fileRelativePath);

            logger.info("开始分析 - 仓库路径: {}", repoPath);
            logger.info("文件路径: {}", absoluteFilePath);
            logger.info("目标行号: {}", lineNumbers);

            // 执行分析
            AnalysisResult result = analyzeCodeDependencies(repoPath, absoluteFilePath,fileRelativePath, lineNumbers, module_name);

            // 输出结果
            printResults(result);

            try (FileWriter file = new FileWriter(outputJsonPath)) {
                Gson gson = new GsonBuilder().setPrettyPrinting().create();
                gson.toJson(result, file);
            } catch (IOException e) {
                e.printStackTrace();
            }

            // 输出美观的txt文件
            String txtOutputPath = outputJsonPath.replace(".json", ".txt");
            outputFormattedText(result, txtOutputPath, lineNumbers);

        } catch (Exception e) {
            logger.error("分析过程中发生错误", e);
            System.exit(1);
        }
    }

    /**
     * 执行代码依赖分析
     */
    public static AnalysisResult analyzeCodeDependencies(String repoPath, String filePath,String fileRelativePath,
                                                         List<Integer> lineNumbers,String module_name) throws Exception {

        // Step 1: 定位方法边界
        logger.info("步骤1: 定位测试函数");
        MethodBoundary methodBoundary = JavaSourceParser.findMethodBoundary(filePath, lineNumbers);
        logger.info("找到行号列表对应的target测试函数: {}", methodBoundary);

        // Step 2: 使用Soot进行依赖分析
        logger.info("步骤2: 执行行依赖分析");
        String target_path = repoPath + File.separator + module_name + File.separator + "target" + File.separator + "test-classes" ;
        String class_path = fileRelativePath.replaceFirst(".*src/test/java/", "").replace(".java", "").replace("/", ".");
//        System.out.println("class_path: " + class_path);
//        System.out.println("target_path: " + target_path);

//        System.out.println(repoPath + File.separator + module_name + File.separator + "target" + File.separator + "test-classes" + File.pathSeparator +
//                repoPath + File.separator + module_name + File.separator + "target" + File.separator + "classes");

//        环境: jdk11, maven3.6.3，Soot4.3.0

//        Set<Integer> allRelatedLines = SootLineSlicer.sliceRelatedLinesInKnownMethod(
//                repoPath,
//                fileRelativePath,
//                lineNumbers,
//                repoPath + File.separator + module_name + File.separator + "target" ,
//                methodBoundary.getMethodSignature(),
//                methodBoundary.getStartLine(),
//                methodBoundary.getEndLine()
//        );

        Map<Integer,Set<Integer>> parse_map = new HashMap<>();
        Set<Integer> total_set = new HashSet<>();

        for(int line: lineNumbers){
            Set<Integer> relatedlines = SootLineSlicer.sliceFromTestLine(
                    target_path,
                    class_path,
                    methodBoundary.getMethodName(),
                    line
            );
            // 将Set转换为有序的LinkedHashSet，保持升序排列
            Set<Integer> sortedRelatedLines = relatedlines.stream()
                    .sorted()
                    .collect(Collectors.toCollection(LinkedHashSet::new));
            List<Integer> temp = new ArrayList<>(sortedRelatedLines);

            parse_map.put(line, sortedRelatedLines);
            total_set.addAll(relatedlines);
            System.out.println("line: " + line + " parsed results: " + temp);
        }

        List<Integer> sortedTotalList = total_set.stream().sorted().collect(Collectors.toList());


//        example
//        Set<Integer> allRelatedLines = SootLineSlicer.sliceFromTestLine(
//                "D:\\identification_update\\update\\repository\\ta4j\\ta4j\\target\\test-classes",
//                "eu.verdelhan.ta4j.analysis.evaluators.DecisionTest",
//                "applyFor",
//                136
//        );



//        Set<Integer> allRelatedLines = TestRelatedLineCollector.collectRelatedLines(
//                repoPath + File.separator + module_name + File.separator + "target" + File.separator + "test-classes" + File.pathSeparator +
//                        repoPath + File.separator + module_name + File.separator + "target" + File.separator + "classes",
//                "ta4j.analysis.evaluators.DecisionTest",
//                new LinkedHashSet<>(lineNumbers),
//                Collections.emptySet(),
//                false
//        );


//        Set<Integer> allRelatedLines = new HashSet<>();

//        System.out.println("Soot分析得到的所有相关行: " + sortedTotalList);


        // Step 3: 过滤结果，只保留方法边界内的行号
        logger.info("步骤3: 过滤结果, 仅保留方法范围内的行");
        Set<Integer> filteredLines = sortedTotalList.stream()
                .filter(methodBoundary::containsLine)
                .collect(Collectors.toSet());

        // 确保输入的行号都包含在结果中
        filteredLines.addAll(lineNumbers);
        List<Integer> sortedfilteredLines = filteredLines.stream().distinct().sorted().collect(Collectors.toList());


        File file = new File(filePath);
        List<String> lines = readLines(file);
        // 使用LinkedHashMap保持插入顺序，并按行号升序插入
        Map<Integer, String> lineContentMap = new LinkedHashMap<>();

        logger.info("最终全部关联行数: {}",
                sortedfilteredLines.size());
        logger.info("最终全部关联行号: {}",
                sortedfilteredLines.stream()
                        .map(String::valueOf)
                        .collect(Collectors.joining(", ")));

        // 按行号升序遍历并构建lineContentMap
        for (Integer line : sortedfilteredLines) {
            if (line > 0 && line <= lines.size()) {
                lineContentMap.put(line, lines.get(line - 1).trim());
            }
        }

//        logger.info("最终焦点行内容: {}", lineContentMap);

        return new AnalysisResult(
                methodBoundary,
                new HashSet<>(lineNumbers),
                sortedfilteredLines, // all related lines after filtering (including query lines)
                parse_map, // query line to related lines map
                lineContentMap  // all related lines to code map(including query lines)
        );
    }

    /**
     * 解析行号字符串
     */
    private static List<Integer> parseLineNumbers(String lineNumbersStr) {
        List<Integer> lineNumbers = new ArrayList<>();

        // 移除方括号并按逗号分割
        String cleaned = lineNumbersStr.replaceAll("[\\[\\]\\s]", "");
        String[] parts = cleaned.split(",");

        for (String part : parts) {
            try {
                int lineNumber = Integer.parseInt(part.trim());
                if (lineNumber > 0) {
                    lineNumbers.add(lineNumber);
                }
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("无效的行号: " + part);
            }
        }

        if (lineNumbers.isEmpty()) {
            throw new IllegalArgumentException("没有提供有效的行号");
        }

        return lineNumbers;
    }

    /**
     * 构建绝对文件路径
     */
    private static String buildAbsoluteFilePath(String repoPath, String relativePath) {
        File repoDir = new File(repoPath);
        if (!repoDir.exists() || !repoDir.isDirectory()) {
            throw new IllegalArgumentException("仓库路径不存在或不是目录: " + repoPath);
        }

        File targetFile = new File(repoDir, relativePath);
        if (!targetFile.exists()) {
            throw new IllegalArgumentException("目标文件不存在: " + targetFile.getAbsolutePath());
        }

        return targetFile.getAbsolutePath();
    }

    /**
     * 打印分析结果
     */
    private static void printResults(AnalysisResult result) {
        System.out.println("\n" + "================================================================================================");
        System.out.println("代码依赖分析结果");
        System.out.println("\n" + "================================================================================================");

        MethodBoundary boundary = result.getMethodBoundary();
        System.out.println("方法信息:");
        System.out.println("  类名: " + boundary.getClassName());
        System.out.println("  方法名: " + boundary.getMethodName());
        System.out.println("  方法签名: " + boundary.getMethodSignature());
        System.out.println("  方法范围: " + boundary.getStartLine() + " - " + boundary.getEndLine());

        System.out.println("\n输入行号: " +
                result.getInputLines().stream()
                        .sorted()
                        .map(String::valueOf)
                        .collect(Collectors.joining(", ")));

        System.out.println("\n分析后的行号列表 (" + result.getAllRelatedLines().size() + "个): " +
                result.getAllRelatedLines().stream()
                        .sorted()
                        .map(String::valueOf)
                        .collect(Collectors.joining(", ")));

        System.out.println("\n每个输入行号对应的关联行号:");
        result.getParse_map().forEach((line, relatedLines) -> {
            String relatedLinesStr = relatedLines.stream()
                    .sorted()
                    .map(String::valueOf)
                    .collect(Collectors.joining(", "));
            System.out.println("  line " + line + ": " + relatedLinesStr);
        });

        System.out.println("\n关联行号对应的代码内容:");
        result.getLineToCodeMap().entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry ->
                        System.out.println("  line " + entry.getKey() + ": " + entry.getValue()));

        System.out.println("\n" + "================================================================================================");
    }

    /**
     * 打印使用说明
     */
    private static void printUsage() {
        System.out.println("用法: java -jar code-dependency-analyzer.jar <repo_path> <file_relative_path> <line_numbers> <output_json>");
        System.out.println();
        System.out.println("参数说明:");
        System.out.println("  repo_path          : Git仓库的绝对路径");
        System.out.println("  file_relative_path : Java文件相对于仓库根目录的路径");
        System.out.println("  line_numbers       : 行号列表，格式如 [15,18,22] 或 15,18,22");
        System.out.println("  output_json        : 输出结果的JSON文件路径");
        System.out.println();
        System.out.println("示例:");
        System.out.println("  java -jar code-dependency-analyzer.jar \"/path/to/repo\" \"src/main/java/com/example/Test.java\" \"[15,18,22]\" \"analysis_result.json\"");
    }

    /**
     * 输出格式化的文本文件
     */
    private static void outputFormattedText(AnalysisResult result, String txtOutputPath, List<Integer> inputLines) {
        try (FileWriter writer = new FileWriter(txtOutputPath, StandardCharsets.UTF_8)) {
            Set<Integer> inputLineSet = new HashSet<>(inputLines);
            
            // 按行号升序输出
            result.getLineToCodeMap().entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .forEach(entry -> {
                        try {
                            Integer lineNumber = entry.getKey();
                            String code = entry.getValue();
                            String marker = inputLineSet.contains(lineNumber) ? " ★" : "  ";
                            String formattedLine = String.format("Line %-3d%s: %s%n", lineNumber, marker, code);
                            writer.write(formattedLine);
                        } catch (IOException e) {
                            logger.error("写入文本文件时出错", e);
                        }
                    });
            
            logger.info("已输出格式化文本文件: {}", txtOutputPath);
        } catch (IOException e) {
            logger.error("创建文本文件时出错: {}", txtOutputPath, e);
        }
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
}
package com.analyzer.utils;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.ParseResult;
import com.github.javaparser.Range;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.body.*;
import com.github.javaparser.ast.stmt.BlockStmt;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

public class JavaParserMethodSpliter {

    public static class MethodBoundary {
        public final String signature;
        public final int startLine; // -1 表示无法获取
        public final int endLine;   // -1 表示无法获取
        public MethodBoundary(String signature, int startLine, int endLine) {
            this.signature = signature;
            this.startLine = startLine;
            this.endLine = endLine;
        }
        @Override public String toString() {
            return signature + " [" + startLine + ", " + endLine + "]";
        }
    }

    public static List<MethodBoundary> analyzeFile(String javaFilePath) throws IOException {
        Path file = Paths.get(javaFilePath).toAbsolutePath().normalize();
        if (!Files.exists(file) || !javaFilePath.endsWith(".java")) {
            throw new IllegalArgumentException("路径不存在或不是 .java 文件: " + file);
        }

        // 3.25.x 的正确用法：通过 ParserConfiguration 指定语言级别
        ParserConfiguration cfg = new ParserConfiguration()
                .setLanguageLevel(ParserConfiguration.LanguageLevel.JAVA_8); // 如需可改为 JAVA_11/JAVA_17
        JavaParser parser = new JavaParser(cfg);

        ParseResult<CompilationUnit> pr = parser.parse(file);
        if (!pr.isSuccessful() || !pr.getResult().isPresent()) {
            throw new RuntimeException("JavaParser 解析失败: " +
                    pr.getProblems().stream().map(Object::toString).collect(Collectors.joining("\n")));
        }
        CompilationUnit cu = pr.getResult().get();

        List<MethodBoundary> out = new ArrayList<>();

        // 只遍历顶层类型，递归进入内部类型，避免 findAll + 递归 的重复统计
        for (TypeDeclaration<?> top : cu.getTypes()) { // 顶层类型列表（官方 API）
            String topFqcn = fqcn(top, cu);
            collectTypeMethodsRecursive(top, topFqcn, out);
        }
        return out;
    }

    /** 递归收集当前类型及其所有嵌套类型的方法/构造器 */
    private static void collectTypeMethodsRecursive(TypeDeclaration<?> td, String fqcn, List<MethodBoundary> out) {
        // 遍历类型体内的成员：方法、构造器、嵌套类型（类/接口/枚举/记录）
        for (BodyDeclaration<?> bd : td.getMembers()) { // 3.25.x: TypeDeclaration#getMembers()
            if (bd instanceof MethodDeclaration) {
                MethodDeclaration md = (MethodDeclaration) bd;
//                System.out.println("Found method: " + md.getNameAsString() + " in " + fqcn);
                int[] lines = methodLines(md);
                out.add(new MethodBoundary(formatSootLikeSignature(fqcn, md), lines[0], lines[1]));
            } else if (bd instanceof ConstructorDeclaration) {
                ConstructorDeclaration cd = (ConstructorDeclaration) bd;
                int[] lines = blockLines(cd.getBody(), cd.getRange().orElse(null));
                out.add(new MethodBoundary(formatSootLikeSignatureForCtor(fqcn, cd), lines[0], lines[1]));
            } else if (bd instanceof TypeDeclaration) {
                // 递归内部类型（包含类/接口/枚举/record）
                TypeDeclaration<?> inner = (TypeDeclaration<?>) bd;
                String innerFqcn = fqcnChild(fqcn, inner);
                collectTypeMethodsRecursive(inner, innerFqcn, out);
            }
        }
    }

    /** 计算方法起止行：优先用方法体范围，接口抽象方法/缺少方法体则退回声明范围 */
    private static int[] methodLines(MethodDeclaration md) {
        if (md.getBody().isPresent()) {
            BlockStmt body = md.getBody().get();
            return blockLines(body, md.getRange().orElse(null));
        } else {
            // 抽象/接口方法：没有方法体，使用声明的 Range
            return rangeLines(md.getRange().orElse(null));
        }
    }

    /** 从块或声明范围提取起止行，任何一端缺失都以 -1 标记 */
    private static int[] blockLines(BlockStmt body, Range declRangeOrNull) {
        Range r = body.getRange().orElse(declRangeOrNull);
        return rangeLines(r);
    }

    private static int[] rangeLines(Range r) {
        if (r == null) return new int[]{-1, -1};
        return new int[]{r.begin.line, r.end.line};
    }

    /** 生成 Soot-like 签名：<fqcn: returnType name(paramTypes)> */
    private static String formatSootLikeSignature(String fqcn, MethodDeclaration md) {
        String ret = md.getType().asString(); // 3.x 推荐使用 asString() 获取类型文本
        String name = md.getNameAsString();
        String params = md.getParameters().stream()
                .map(p -> p.getType().asString())
                .collect(Collectors.joining(", "));
        return "<" + fqcn + ": " + ret + " " + name + "(" + params + ")>";
    }

    /** 构造器的 Soot-like 签名：<fqcn: void <init>(paramTypes)> */
    private static String formatSootLikeSignatureForCtor(String fqcn, ConstructorDeclaration cd) {
        String params = cd.getParameters().stream()
                .map(p -> p.getType().asString())
                .collect(Collectors.joining(", "));
        return "<" + fqcn + ": void <init>(" + params + ")>";
    }

    /** 计算类型的 FQCN：优先使用 TypeDeclaration#getFullyQualifiedName() */
    private static String fqcn(TypeDeclaration<?> td, CompilationUnit cu) {
        return td.getFullyQualifiedName()
                .orElseGet(() -> {
                    String pkg = cu.getPackageDeclaration().map(pd -> pd.getNameAsString()).orElse("");
                    return pkg.isEmpty() ? td.getNameAsString() : pkg + "." + td.getNameAsString();
                });
    }

    /** 子类型 FQCN */
    private static String fqcnChild(String parentFqcn, TypeDeclaration<?> child) {
        return parentFqcn + "." + child.getNameAsString();
    }

    public static void main(String[] args) throws Exception {
        String path = (args.length > 0) ? args[0]
                : "D:\\identification_update\\update\\repository\\ta4j\\ta4j\\src\\test\\java\\eu\\verdelhan\\ta4j\\analysis\\evaluators\\DecisionTest.java";
        List<MethodBoundary> list = analyzeFile(path);
        list.forEach(System.out::println);
    }
}

package com.analyzer;

import sootup.core.inputlocation.AnalysisInputLocation;
import sootup.core.jimple.basic.Immediate;
import sootup.core.jimple.common.expr.AbstractInvokeExpr;
import sootup.core.jimple.common.ref.JFieldRef;
import sootup.core.jimple.common.stmt.*;
import sootup.core.model.Body;
import sootup.core.signatures.FieldSignature;
import sootup.core.signatures.MethodSignature;
import sootup.core.types.Type;
import sootup.java.bytecode.inputlocation.JavaClassPathAnalysisInputLocation;
import sootup.java.core.JavaIdentifierFactory;
import sootup.java.core.JavaSootClass;
import sootup.java.core.JavaSootMethod;
import sootup.java.core.types.JavaClassType;
import sootup.java.core.views.JavaView;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.Collectors;

/**
 * SootUp 1.3.0 Complete Test Method Dependency Analyzer
 */
public class TestMethodDependencyAnalyzer {

    // ==================== Configuration Parameters (from CLI) ====================
    // 移除所有硬编码的 static final 配置，改为实例字段由命令行传入
    private final String projectName;
    private final String commitId;
    private final String sampleId;

    private final String baseDir;
    private final String classesDir;
    private final String testClassesDir;

    private final String targetClassPath;   // 斜杠分隔
    private final String targetMethodName;
    private final String[] targetMethodParamTypes;

    private final String methodBodyOutputFile;
    private final String dependencyOutputFile;

    // ==================== Implementation ====================
    private final JavaView view;
    private final JavaIdentifierFactory identifierFactory;
    private final String targetClassName;

    // Output file writers
    private PrintWriter methodBodyWriter;
    private PrintWriter dependencyWriter;

    // 用命令行参数构造
    public TestMethodDependencyAnalyzer(
            String projectName,
            String commitId,
            String sampleId,
            String baseDir,
            String classesDir,
            String testClassesDir,
            String targetClassPath,
            String targetMethodName,
            String[] targetMethodParamTypes,
            String methodBodyOutputFile,
            String dependencyOutputFile
    ) throws Exception {
        this.projectName = projectName;
        this.commitId = commitId;
        this.sampleId = sampleId;

        this.baseDir = baseDir;
        this.classesDir = classesDir;
        this.testClassesDir = testClassesDir;

        this.targetClassPath = targetClassPath;
        this.targetMethodName = targetMethodName;
        this.targetMethodParamTypes = targetMethodParamTypes != null ? targetMethodParamTypes : new String[0];

        this.methodBodyOutputFile = methodBodyOutputFile;
        this.dependencyOutputFile = dependencyOutputFile;

        this.identifierFactory = JavaIdentifierFactory.getInstance();
        this.view = createJavaViewFromBytecode();
        // Convert class name format: slash to dot
        this.targetClassName = convertPathToClassName(this.targetClassPath);

        // Initialize output file writers
        initializeOutputWriters();

        System.out.println("Target class path: " + this.targetClassPath);
        System.out.println("Converted class name: " + targetClassName);
    }

    /**
     * Convert path format class name to dot format
     * Example: org/ta4j/core/utils/BarSeriesUtilsTest -> org.ta4j.core.utils.BarSeriesUtilsTest
     */
    private String convertPathToClassName(String classPath) {
        return classPath.replace('/', '.');
    }

    /**
     * Initialize output file writers
     */
    private void initializeOutputWriters() throws IOException {
        // Ensure the directories exist
        File methodBodyDir = new File(methodBodyOutputFile).getParentFile();
        if (methodBodyDir != null && !methodBodyDir.exists()) {
            boolean dirsCreated = methodBodyDir.mkdirs();
            if (dirsCreated) {
                System.out.println("Created directories for method body output file: " + methodBodyDir);
            } else {
                System.out.println("Failed to create directories for method body output file.");
            }
        }

        File dependencyDir = new File(dependencyOutputFile).getParentFile();
        if (dependencyDir != null && !dependencyDir.exists()) {
            boolean dirsCreated = dependencyDir.mkdirs();
            if (dirsCreated) {
                System.out.println("Created directories for dependency output file: " + dependencyDir);
            } else {
                System.out.println("Failed to create directories for dependency output file.");
            }
        }

        // Initialize output file writers (force UTF-8)
        methodBodyWriter = new PrintWriter(
                Files.newBufferedWriter(Paths.get(methodBodyOutputFile), StandardCharsets.UTF_8)
        );
        dependencyWriter = new PrintWriter(
                Files.newBufferedWriter(Paths.get(dependencyOutputFile), StandardCharsets.UTF_8)
        );

        System.out.println("Output files created:");
        System.out.println("  Method body analysis result: " + methodBodyOutputFile);
        System.out.println("  Dependency analysis result: " + dependencyOutputFile);
    }

    /**
     * Close output file writers
     */
    private void closeOutputWriters() {
        if (methodBodyWriter != null) {
            methodBodyWriter.close();
        }
        if (dependencyWriter != null) {
            dependencyWriter.close();
        }
    }

    /**
     * Output to both console and specified file
     */
    private void printToMethodBody(String message) {
        System.out.println(message);
        if (methodBodyWriter != null) {
            methodBodyWriter.println(message);
            methodBodyWriter.flush();
        }
    }

    private void printToDependency(String message) {
        System.out.println(message);
        if (dependencyWriter != null) {
            dependencyWriter.println(message);
            dependencyWriter.flush();
        }
    }

    private void printToBoth(String message) {
        System.out.println(message);
        if (methodBodyWriter != null) {
            methodBodyWriter.println(message);
            methodBodyWriter.flush();
        }
        if (dependencyWriter != null) {
            dependencyWriter.println(message);
            dependencyWriter.flush();
        }
    }

    private JavaView createJavaViewFromBytecode() throws Exception {
        System.out.println("Initializing SootUp analysis environment from bytecode...");

        Path classesPath = Paths.get(baseDir, classesDir);
        Path testClassesPath = Paths.get(baseDir, testClassesDir);

        System.out.println("Main program classes path: " + classesPath);
        System.out.println("Test classes path: " + testClassesPath);

        if (!classesPath.toFile().exists()) {
            throw new RuntimeException("Cannot find compiled class files, please compile the project first: " + classesPath);
        }

        if (!testClassesPath.toFile().exists()) {
            throw new RuntimeException("Cannot find compiled test class files, please compile the project first: " + testClassesPath);
        }

        List<AnalysisInputLocation> inputLocations = new ArrayList<>();
        inputLocations.add(new JavaClassPathAnalysisInputLocation(classesPath.toString()));
        inputLocations.add(new JavaClassPathAnalysisInputLocation(testClassesPath.toString()));

        JavaView javaView = new JavaView(inputLocations);
        System.out.println("JavaView created successfully (bytecode mode)");

        return javaView;
    }

    /**
     * Complete dependency analysis
     */
    public DependencyAnalysisResult analyzeTestMethodDependencies() {
        printToBoth("\nStarting test method dependency analysis...");
        printToBoth("Target class: " + targetClassName);
        printToBoth("Target method: " + targetMethodName);

        DependencyAnalysisResult result = new DependencyAnalysisResult();

        try {
            // 1. Get target class
            JavaClassType targetClassType = identifierFactory.getClassType(targetClassName);
            Optional<JavaSootClass> targetClassOpt = view.getClass(targetClassType);

            if (!targetClassOpt.isPresent()) {
                listAvailableClasses();
                throw new RuntimeException("Cannot find target class: " + targetClassName);
            }

            JavaSootClass targetClass = targetClassOpt.get();
            result.targetClass = targetClass;
            printToBoth("Found target class: " + targetClass.getType());

            // 2. Get target method
            JavaSootMethod targetMethod = findTargetMethod(targetClass);
            if (targetMethod == null) {
                listAvailableMethods(targetClass);
                throw new RuntimeException("Cannot find target method: " + targetMethodName);
            }

            result.targetMethod = targetMethod;
            printToBoth("Found target method: " + targetMethod.getSignature());

            // 3. Detailed dependency analysis
            analyzeMethodBody(targetMethod, result);
            analyzeMethodCalls(targetMethod, result);
            analyzeFieldAccess(targetMethod, result);
            analyzeSameClassMethodRelations(targetClass, targetMethod, result);
            analyzeClassDependencies(targetMethod, result);

            printToBoth("Dependency analysis completed!");

        } catch (Exception e) {
            String errorMsg = "Error occurred during analysis: " + e.getMessage();
            printToBoth(errorMsg);
            e.printStackTrace();
        }

        return result;
    }

    /**
     * Analyze detailed structure of method body
     */
    private void analyzeMethodBody(JavaSootMethod method, DependencyAnalysisResult result) {
        printToMethodBody("\n=== Analyzing Method Body Structure ===");

        if (!method.hasBody()) {
            printToMethodBody("Method has no body (might be abstract method or interface method)");
            return;
        }

        Body body = method.getBody();
        Collection<Stmt> statements = body.getStmts();

        printToMethodBody("Method body contains " + statements.size() + " statements:");

        int stmtIndex = 1;
        for (Stmt stmt : statements) {
            printToMethodBody("  " + stmtIndex + ". [" + stmt.getClass().getSimpleName() + "] " + stmt);

            // Detailed analysis for each type of statement
            analyzeStatement(stmt, result, stmtIndex);

            stmtIndex++;
        }

        result.totalStatements = statements.size();
    }

    /**
     * Analyze single statement
     */
    private void analyzeStatement(Stmt stmt, DependencyAnalysisResult result, int index) {
        result.allStatements.add(new StatementInfo(index, stmt));

        // Different analysis based on statement type
        if (stmt instanceof JAssignStmt) {
            analyzeAssignmentStatement((JAssignStmt) stmt, result);
        } else if (stmt instanceof JInvokeStmt) {
            analyzeInvokeStatement((JInvokeStmt) stmt, result);
        } else if (stmt instanceof JReturnStmt) {
            analyzeReturnStatement((JReturnStmt) stmt, result);
        } else if (stmt instanceof JIfStmt) {
            analyzeIfStatement((JIfStmt) stmt, result);
        }
    }

    /**
     * Analyze assignment statement
     */
    private void analyzeAssignmentStatement(JAssignStmt stmt, DependencyAnalysisResult result) {
        printToMethodBody("    → Assignment statement analysis:");
        printToMethodBody("      Left operand: " + stmt.getLeftOp() + " (type: " + stmt.getLeftOp().getClass().getSimpleName() + ")");
        printToMethodBody("      Right operand: " + stmt.getRightOp() + " (type: " + stmt.getRightOp().getClass().getSimpleName() + ")");

        // Analyze method calls in right operand
        if (stmt.getRightOp() instanceof AbstractInvokeExpr) {
            AbstractInvokeExpr invokeExpr = (AbstractInvokeExpr) stmt.getRightOp();
            analyzeMethodInvocation(invokeExpr, result);
        }

        // Analyze field access
        if (stmt.getLeftOp() instanceof JFieldRef) {
            JFieldRef fieldRef = (JFieldRef) stmt.getLeftOp();
            result.accessedFields.add(fieldRef.getFieldSignature());
            printToMethodBody("      → Accessing field: " + fieldRef.getFieldSignature());
        }

        if (stmt.getRightOp() instanceof JFieldRef) {
            JFieldRef fieldRef = (JFieldRef) stmt.getRightOp();
            result.accessedFields.add(fieldRef.getFieldSignature());
            printToMethodBody("      → Reading field: " + fieldRef.getFieldSignature());
        }
    }

    /**
     * Analyze invoke statement
     */
    private void analyzeInvokeStatement(JInvokeStmt stmt, DependencyAnalysisResult result) {
        printToMethodBody("    → Method invocation statement analysis:");
        AbstractInvokeExpr invokeExpr = stmt.getInvokeExpr();
        analyzeMethodInvocation(invokeExpr, result);
    }

    /**
     * Analyze return statement
     */
    private void analyzeReturnStatement(JReturnStmt stmt, DependencyAnalysisResult result) {
        printToMethodBody("    → Return statement analysis:");
        if (stmt.getOp() != null) {
            printToMethodBody("      Return value: " + stmt.getOp() + " (type: " + stmt.getOp().getClass().getSimpleName() + ")");
        } else {
            printToMethodBody("      Return void");
        }
    }

    /**
     * Analyze conditional statement - Fixed version
     */
    private void analyzeIfStatement(JIfStmt stmt, DependencyAnalysisResult result) {
        printToMethodBody("    → Conditional statement analysis:");
        printToMethodBody("      Condition expression: " + stmt.getCondition());

        // Fix: In SootUp 1.3.0, JIfStmt might not have getTarget() method
        // We can get jump information through other ways, or simply skip this information
        try {
            // Try to get more information, skip if method doesn't exist
            printToMethodBody("      Conditional statement details: " + stmt.toString());
        } catch (Exception e) {
            printToMethodBody("      Cannot get jump target information");
        }

        result.conditionalStatements++;
    }

    /**
     * Analyze method invocation - Fixed version
     */
    private void analyzeMethodInvocation(AbstractInvokeExpr invokeExpr, DependencyAnalysisResult result) {
        MethodSignature methodSig = invokeExpr.getMethodSignature();
        result.calledMethods.add(methodSig);

        printToMethodBody("      → Calling method: " + methodSig);
        printToMethodBody("        Invocation type: " + invokeExpr.getClass().getSimpleName());
        printToMethodBody("        Target class: " + methodSig.getDeclClassType());
        printToMethodBody("        Method name: " + methodSig.getName());
        printToMethodBody("        Parameter types: " + methodSig.getParameterTypes());

        // Fix: Handle parameter type differences
        List<Immediate> args = invokeExpr.getArgs();
        if (!args.isEmpty()) {
            printToMethodBody("        Arguments:");
            for (int i = 0; i < args.size(); i++) {
                Immediate arg = args.get(i);
                printToMethodBody("          " + (i + 1) + ". " + arg + " (type: " + arg.getClass().getSimpleName() + ")");
            }
        }

        // Check if it's a same-class method call
        String currentClassName = result.targetClass.getType().toString();
        String calledClassName = methodSig.getDeclClassType().toString();

        if (currentClassName.equals(calledClassName)) {
            result.sameClassMethodCalls.add(methodSig);
            printToMethodBody("        ★ This is a same-class method call!");
        }

        // Check if it's a test-related method call
        if (isTestRelatedMethod(methodSig)) {
            result.testRelatedMethodCalls.add(methodSig);
            printToMethodBody("        ★ This is a test-related method call!");
        }
    }

    /**
     * Analyze method call dependencies
     */
    private void analyzeMethodCalls(JavaSootMethod method, DependencyAnalysisResult result) {
        printToDependency("\n=== Method Call Dependency Analysis ===");

        if (result.calledMethods.isEmpty()) {
            printToDependency("This method does not call any other methods");
            return;
        }

        printToDependency("This method calls a total of " + result.calledMethods.size() + " methods:");

        // Group called methods by class name
        Map<String, List<MethodSignature>> methodsByClass = result.calledMethods.stream()
                .collect(Collectors.groupingBy(ms -> ms.getDeclClassType().toString()));

        for (Map.Entry<String, List<MethodSignature>> entry : methodsByClass.entrySet()) {
            printToDependency("  Class " + entry.getKey() + ":");
            for (MethodSignature method_sig : entry.getValue()) {
                printToDependency("    - " + method_sig.getName() + method_sig.getParameterTypes());
            }
        }
    }

    /**
     * Analyze field access
     */
    private void analyzeFieldAccess(JavaSootMethod method, DependencyAnalysisResult result) {
        printToDependency("\n=== Field Access Analysis ===");

        if (result.accessedFields.isEmpty()) {
            printToDependency("This method does not access any fields");
            return;
        }

        printToDependency("This method accesses " + result.accessedFields.size() + " fields:");
        for (FieldSignature fieldSig : result.accessedFields) {
            printToDependency("  - " + fieldSig.getDeclClassType() + "." + fieldSig.getName() + " : " + fieldSig.getType());
        }
    }

    /**
     * Analyze same-class method relations
     */
    private void analyzeSameClassMethodRelations(JavaSootClass targetClass, JavaSootMethod targetMethod, DependencyAnalysisResult result) {
        printToDependency("\n=== Same-Class Method Relation Analysis ===");

        Set<JavaSootMethod> allMethods = targetClass.getMethods();

        for (JavaSootMethod method : allMethods) {
            if (!method.equals(targetMethod)) {
                result.sameClassMethods.add(method);

                // Check if this method calls the target method
                if (methodCallsTarget(method, targetMethod, result)) {
                    result.methodsThatCallTarget.add(method);
                }
            }
        }

        printToDependency("Other methods in same class: " + result.sameClassMethods.size());
        printToDependency("Same-class methods that call target method: " + result.methodsThatCallTarget.size());
        printToDependency("Same-class methods called by target method: " + result.sameClassMethodCalls.size());

        if (!result.methodsThatCallTarget.isEmpty()) {
            printToDependency("\nSame-class methods that call target method:");
            for (JavaSootMethod method : result.methodsThatCallTarget) {
                printToDependency("  - " + method.getName() + method.getSignature().getParameterTypes());
            }
        }

        if (!result.sameClassMethodCalls.isEmpty()) {
            printToDependency("\nSame-class methods called by target method:");
            for (MethodSignature methodSig : result.sameClassMethodCalls) {
                printToDependency("  - " + methodSig.getName() + methodSig.getParameterTypes());
            }
        }
    }

    /**
     * Check if method calls target method
     */
    private boolean methodCallsTarget(JavaSootMethod method, JavaSootMethod targetMethod, DependencyAnalysisResult result) {
        if (!method.hasBody()) {
            return false;
        }

        Body body = method.getBody();
        String targetMethodName = targetMethod.getName();

        for (Stmt stmt : body.getStmts()) {
            if (stmt instanceof JInvokeStmt) {
                JInvokeStmt invokeStmt = (JInvokeStmt) stmt;
                MethodSignature calledMethod = invokeStmt.getInvokeExpr().getMethodSignature();
                if (calledMethod.getName().equals(targetMethodName)) {
                    return true;
                }
            } else if (stmt instanceof JAssignStmt) {
                JAssignStmt assignStmt = (JAssignStmt) stmt;
                if (assignStmt.getRightOp() instanceof AbstractInvokeExpr) {
                    AbstractInvokeExpr invokeExpr = (AbstractInvokeExpr) assignStmt.getRightOp();
                    MethodSignature calledMethod = invokeExpr.getMethodSignature();
                    if (calledMethod.getName().equals(targetMethodName)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * Analyze class dependencies
     */
    private void analyzeClassDependencies(JavaSootMethod method, DependencyAnalysisResult result) {
        printToDependency("\n=== Class Dependency Analysis ===");

        Set<String> dependentClasses = new HashSet<>();

        // Extract dependent classes from method calls
        for (MethodSignature methodSig : result.calledMethods) {
            dependentClasses.add(methodSig.getDeclClassType().toString());
        }

        // Extract dependent classes from field access
        for (FieldSignature fieldSig : result.accessedFields) {
            dependentClasses.add(fieldSig.getDeclClassType().toString());
        }

        // Remove self class
        dependentClasses.remove(result.targetClass.getType().toString());

        result.dependentClasses.addAll(dependentClasses);

        printToDependency("This method depends on " + dependentClasses.size() + " external classes:");
        for (String className : dependentClasses) {
            printToDependency("  - " + className);
        }
    }

    /**
     * Check if it's a test-related method
     */
    private boolean isTestRelatedMethod(MethodSignature methodSig) {
        String className = methodSig.getDeclClassType().toString();
        String methodName = methodSig.getName();

        return className.contains("junit") ||
                className.contains("Assert") ||
                className.contains("Test") ||
                methodName.startsWith("assert") ||
                methodName.equals("assertEquals") ||
                methodName.equals("assertTrue") ||
                methodName.equals("assertFalse");
    }

    private void listAvailableClasses() {
        System.out.println("Available classes list:");
        Collection<JavaSootClass> allClasses = view.getClasses();
        int count = 0;
        for (JavaSootClass cls : allClasses) {
            // 使用 projectName 过滤，避免写死 ta4j
            if (cls.getType().toString().contains(projectName) && count < 50) {
                System.out.println("  - " + cls.getType());
                count++;
            }
        }
    }

    private void listAvailableMethods(JavaSootClass targetClass) {
        System.out.println("Available methods in class:");
        Set<JavaSootMethod> allMethods = targetClass.getMethods();
        for (JavaSootMethod method : allMethods) {
            System.out.println("  - " + method.getName() + " " + method.getSignature());
        }
    }

    private JavaSootMethod findTargetMethod(JavaSootClass targetClass) {
        Set<JavaSootMethod> methods = targetClass.getMethods();
        for (JavaSootMethod method : methods) {
            if (method.getName().equals(targetMethodName)) {
                if (targetMethodParamTypes.length > 0) {
                    // Parameter matching logic
                    List<String> methodParamTypes = method.getSignature().getParameterTypes()
                            .stream()
                            .map(Type::toString)
                            .collect(Collectors.toList());

                    if (Arrays.equals(targetMethodParamTypes, methodParamTypes.toArray(new String[0]))) {
                        return method;
                    }
                } else {
                    return method;
                }
            }
        }
        return null;
    }

    /**
     * Statement information class
     */
    public static class StatementInfo {
        public int index;
        public Stmt statement;

        public StatementInfo(int index, Stmt statement) {
            this.index = index;
            this.statement = statement;
        }
    }

    /**
     * Complete dependency analysis result
     */
    public static class DependencyAnalysisResult {
        public JavaSootClass targetClass;
        public JavaSootMethod targetMethod;
        public int totalStatements = 0;
        public int conditionalStatements = 0;

        // Statement analysis
        public List<StatementInfo> allStatements = new ArrayList<>();

        // Method call analysis
        public Set<MethodSignature> calledMethods = new HashSet<>();
        public Set<MethodSignature> sameClassMethodCalls = new HashSet<>();
        public Set<MethodSignature> testRelatedMethodCalls = new HashSet<>();

        // Field access analysis
        public Set<FieldSignature> accessedFields = new HashSet<>();

        // Same-class method relations
        public List<JavaSootMethod> sameClassMethods = new ArrayList<>();
        public List<JavaSootMethod> methodsThatCallTarget = new ArrayList<>();

        // Class dependencies
        public Set<String> dependentClasses = new HashSet<>();

        public void printSummary() {
            System.out.println("\n==================== Complete Dependency Analysis Result Summary ====================");
            System.out.println("Target class: " + (targetClass != null ? targetClass.getType() : "Not found"));
            System.out.println("Target method: " + (targetMethod != null ? targetMethod.getSignature() : "Not found"));

            System.out.println("\n--- Method Body Analysis ---");
            System.out.println("Total statements: " + totalStatements);
            System.out.println("Conditional statements: " + conditionalStatements);

            System.out.println("\n--- Method Call Analysis ---");
            System.out.println("Total called methods: " + calledMethods.size());
            System.out.println("Same-class method calls: " + sameClassMethodCalls.size());
            System.out.println("Test-related method calls: " + testRelatedMethodCalls.size());

            System.out.println("\n--- Field Access Analysis ---");
            System.out.println("Accessed fields: " + accessedFields.size());

            System.out.println("\n--- Same-Class Method Relations ---");
            System.out.println("Other methods in same class: " + sameClassMethods.size());
            System.out.println("Same-class methods that call target method: " + methodsThatCallTarget.size());

            System.out.println("\n--- Class Dependencies ---");
            System.out.println("Dependent external classes: " + dependentClasses.size());

            System.out.println("\n==================== Detailed Analysis Completed ====================");
        }
    }

    public static void main(String[] args) {
        // 期望参数顺序：
        // 0: PROJECT_NAME
        // 1: COMMIT_ID
        // 2: SAMPLE_ID
        // 3: BASE_DIR
        // 4: CLASSES_DIR
        // 5: TEST_CLASSES_DIR
        // 6: TARGET_CLASS_PATH
        // 7: TARGET_METHOD_NAME
        // 8: TARGET_METHOD_PARAM_TYPES (逗号分隔，空字符串表示无参)
        // 9: OUTPUT_DIR
        if (args == null || args.length != 10) {
            System.err.println("Usage: java -jar <jarfile> PROJECT_NAME COMMIT_ID SAMPLE_ID BASE_DIR CLASSES_DIR TEST_CLASSES_DIR TARGET_CLASS_PATH TARGET_METHOD_NAME TARGET_METHOD_PARAM_TYPES OUTPUT_DIR");
            System.err.println("Example: java -jar analyzer.jar demoProj 123abc 1 D:\\repo target\\classes target\\test-classes com/example/FooTest testMethod \"java.lang.String,int\" D:\\out");
            System.err.println("Note: TARGET_METHOD_PARAM_TYPES 为空时请传空字符串：");
            System.err.println("  - Windows CMD: \"\"");
            System.err.println("  - PowerShell: ''");
            System.err.println("  - Bash/sh: \"\"");
            System.err.println("  也可传 '-', 'null', 'none', '[]'（已兼容）");
            return;
        }

        String projectName = args[0];
        String commitId = args[1];
        String sampleId = args[2];

        String baseDir = args[3];
        String classesDir = args[4];
        String testClassesDir = args[5];

        String targetClassPath = args[6];
        String targetMethodName = args[7];
        String[] targetMethodParamTypes = parseParamTypesArg(args[8]);

        String outputDir = args[9];
        // 组装输出文件路径：<OUTPUT_DIR>/<PROJECT_NAME>/<COMMIT_ID>/<SAMPLE_ID>/(method|dependency).txt
        String methodBodyOutputFile = Paths.get(outputDir, projectName, commitId, sampleId, "method_body_JIMPLE_IR.txt").toString();
        String dependencyOutputFile = Paths.get(outputDir, projectName, commitId, sampleId, "dependency_analysis.txt").toString();

        TestMethodDependencyAnalyzer analyzer = null;
        try {
            analyzer = new TestMethodDependencyAnalyzer(
                    projectName,
                    commitId,
                    sampleId,
                    baseDir,
                    classesDir,
                    testClassesDir,
                    targetClassPath,
                    targetMethodName,
                    targetMethodParamTypes,
                    methodBodyOutputFile,
                    dependencyOutputFile
            );
            DependencyAnalysisResult result = analyzer.analyzeTestMethodDependencies();
            result.printSummary();

            System.out.println("\nAnalysis results saved to files:");
            System.out.println("  Method body analysis: " + methodBodyOutputFile);
            System.out.println("  Dependency analysis: " + dependencyOutputFile);

        } catch (Exception e) {
            System.err.println("Program execution failed: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Ensure file writers are closed
            if (analyzer != null) {
                analyzer.closeOutputWriters();
            }
        }
    }

    // 支持解析逗号分隔的参数类型列表；空或空串返回空数组
    private static String[] parseParamTypesArg(String s) {
        if (s == null) return new String[0];
        String trimmed = s.trim();
        // 兼容多种“空”的占位写法
        if (trimmed.isEmpty()
                || trimmed.equalsIgnoreCase("null")
                || trimmed.equalsIgnoreCase("none")
                || trimmed.equals("-")
                || trimmed.equals("[]")) {
            return new String[0];
        }
        // 允许使用逗号分隔，并对每项 trim，过滤空字符串
        return Arrays.stream(trimmed.split(","))
                .map(String::trim)
                .filter(str -> !str.isEmpty())
                .toArray(String[]::new);
    }
}


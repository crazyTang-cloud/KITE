package com.analyzer.utils;

import soot.*;
import soot.jimple.toolkits.callgraph.CallGraph;
import soot.jimple.AssignStmt;
import soot.jimple.InvokeStmt;
import soot.jimple.Stmt;
import soot.options.Options;
import soot.toolkits.graph.UnitGraph;
import soot.toolkits.graph.ExceptionalUnitGraph;
import soot.toolkits.scalar.SimpleLocalDefs;
import soot.toolkits.scalar.SimpleLocalUses;
import soot.toolkits.scalar.UnitValueBoxPair;
import soot.util.Chain;
import java.util.*;
import java.io.*;
import org.json.JSONObject;
import org.json.JSONArray;

public class SootLineSlicer {

    static Set<Integer> targetLines = new HashSet<>();
    static Set<Integer> otherLines = new HashSet<>();
    public static void main(String[] args) throws Exception {
        if (args.length != 4) {
            System.err.println("Usage: java SootDependencyExtractor <target_class_dir> <target_class> <line_numbers_comma_separated> <other line numbers>");
            System.exit(1);
        }

        String classPath = args[0];
        String targetClass = args[1];
        // String targetMethod = args[2];
        String lineArg = args[2];
        String otherLineArg = args[3];

        loadTargetLines(lineArg, otherLineArg);

        // System.out.println("Target lines: " + targetLines);
        // System.out.println("Other lines: " + otherLines);

        G.reset();
        Options.v().set_prepend_classpath(true);
        Options.v().set_soot_classpath(classPath);
        Options.v().set_src_prec(Options.src_prec_class);
        Options.v().set_process_dir(Collections.singletonList(classPath));
        Options.v().set_output_format(Options.output_format_none);
        Options.v().set_whole_program(true);
        Options.v().set_allow_phantom_refs(true);
        Options.v().set_keep_line_number(true);
        // Options.v().set_allow_phantom_refs(true);
        // Options.v().set_no_bodies_for_excluded(true);

        SootClass sc = Scene.v().loadClassAndSupport(targetClass);
        sc.setApplicationClass();
        Scene.v().loadNecessaryClasses();

        List<JSONObject> results = new ArrayList<>();
        JSONObject classInfo = extractClassInfo(sc);

        // boolean noActiveMethod = true;
        for (SootMethod method : sc.getMethods()) {
            if (method.isPrivate()) {
                continue; // 跳过私有方法
            }
            // if (!method.hasActiveBody()) {
            //     continue; // 或者记录 warning，跳过该方法
            // }
            // if (!method.isConcrete()) continue;

            // if (!method.getName().equals(targetMethod)) {
            //     continue;
            // }
            // noActiveMethod = false;
            // System.out.println("Analyzing method: " + method.getSignature());

            JSONObject result = new JSONObject();

            Body body = method.retrieveActiveBody();
            // if (body == null) {
            //     System.out.println("No active body for method: " + method.getSignature());
            // }
            Chain<Unit> units = body.getUnits();


            JSONArray analyzedOtherLines = new JSONArray();

            boolean containsTarget = false;
            boolean containsOther = false;
            Map<Integer, Unit> lineToUnit = new HashMap<>();
            for (Unit u : units) {
                int lineNumber = u.getJavaSourceStartLineNumber();
                // System.out.println("Line number: " + lineNumber);
                if (targetLines.contains(lineNumber)) {
                    // System.out.println("Target line number contains: " + lineNumber);
                    containsTarget = true;
                    lineToUnit.put(lineNumber, u);
                }
                if (otherLines.contains(lineNumber)) {
                    // System.out.println("Other line number contains: " + lineNumber);
                    analyzedOtherLines.put(String.valueOf(lineNumber));
                    containsOther = true;
                }
            }

            // System.out.println("Contains target: " + containsTarget);
            // System.out.println("Contains other: " + containsOther);
            // System.out.println("judge: " + (!containsTarget && !containsOther));
            if (!containsTarget&&!containsOther) continue;

            result.put("method", method.getSignature());

            // 提取方法的起止代码行号范围
            int minLine = Integer.MAX_VALUE;
            int maxLine = Integer.MIN_VALUE;
            for (Unit u : units) {
                int line = u.getJavaSourceStartLineNumber();
                if (line > 0) { // 忽略无效行号
                    minLine = Math.min(minLine, line);
                    maxLine = Math.max(maxLine, line);
                }
            }
            if (minLine <= maxLine) {
                JSONArray methodLineRange = new JSONArray();
                methodLineRange.put(minLine);
                methodLineRange.put(maxLine);
                result.put("method_line_range", methodLineRange);
            } else {
                result.put("method_line_range", JSONObject.NULL); // 如果无有效行号
            }

            if (containsOther) {
                result.put("other_lines", analyzedOtherLines);
            }

            if (!containsTarget) {
                for (String key : classInfo.keySet()) {
                    result.put(key, classInfo.get(key));
                }
                results.add(result);
                continue;
            }

            ExceptionalUnitGraph cfg = new ExceptionalUnitGraph(body);
            SimpleLocalDefs localDefs = new SimpleLocalDefs(cfg);
            SimpleLocalUses localUses = new SimpleLocalUses(cfg, localDefs);

            JSONObject analyzedLines = new JSONObject();
            result.put("analyzed_lines", analyzedLines);

            for (Map.Entry<Integer, Unit> entry : lineToUnit.entrySet()) {
                int targetLine = entry.getKey();
                Unit targetUnit = entry.getValue();

                Set<Unit> forwardSlice = forwardSlice(cfg, targetUnit);
                Set<Unit> backwardSlice = backwardSlice(cfg, targetUnit);

                JSONArray forwardSliceLines = new JSONArray();
                for (Unit u : forwardSlice) {
                    forwardSliceLines.put(u.getJavaSourceStartLineNumber());
                }

                JSONArray backwardSliceLines = new JSONArray();
                for (Unit u : backwardSlice) {
                    backwardSliceLines.put(u.getJavaSourceStartLineNumber());
                }

                JSONObject lineInfo = new JSONObject();
                lineInfo.put("forward_slice", forwardSliceLines);
                lineInfo.put("backward_slice", backwardSliceLines);

                analyzedLines.put(String.valueOf(targetLine), lineInfo);
            }
            for (String key : classInfo.keySet()) {
                result.put(key, classInfo.get(key));
            }


            JSONArray paramToTargetPaths = new JSONArray();

            // 处理每个方法参数
            for (int i = 0; i < method.getParameterCount(); i++) {
                Local paramLocal = body.getParameterLocal(i);

                for (Map.Entry<Integer, Unit> entry : lineToUnit.entrySet()) {
                    int targetLine = entry.getKey();
                    Unit targetUnit = entry.getValue();

                    // 使用 BFS 从参数出发，寻找能到达 targetUnit 的路径
                    List<List<Unit>> paths = findPathsFromParamToTarget(paramLocal, targetUnit, cfg);

                    for (List<Unit> path : paths) {
                        JSONArray pathLines = new JSONArray();
                        for (Unit u : path) {
                            pathLines.put(u.getJavaSourceStartLineNumber());
                        }

                        JSONObject pathObj = new JSONObject();
                        pathObj.put("parameter_index", i);
                        pathObj.put("target_line", targetLine);
                        pathObj.put("path_lines", pathLines);

                        paramToTargetPaths.put(pathObj);
                    }
                }
            }

            result.put("param_to_target_paths", paramToTargetPaths);

            results.add(result);
        }
        System.out.println(results.toString());  // pretty print JSON
    }

    // static void loadTargetLines(String file) throws IOException {
    //     BufferedReader br = new BufferedReader(new FileReader(file));
    //     String line;
    //     while ((line = br.readLine()) != null) {
    //         targetLines.add(Integer.parseInt(line.trim()));
    //     }
    //     br.close();
    // }
    private static List<List<Unit>> findPathsFromParamToTarget(Local param, Unit targetUnit, UnitGraph cfg) {
        List<List<Unit>> resultPaths = new ArrayList<>();
        Deque<List<Unit>> worklist = new ArrayDeque<>();

        for (Unit unit : cfg.getHeads()) {
            if (unit instanceof AssignStmt) {
                Value leftOp = ((AssignStmt) unit).getLeftOp();
                Value rightOp = ((AssignStmt) unit).getRightOp();
                if (rightOp instanceof Local && rightOp.equals(param)) {
                    List<Unit> startPath = new ArrayList<>();
                    startPath.add(unit);
                    worklist.add(startPath);
                }
            }
        }

        while (!worklist.isEmpty()) {
            List<Unit> path = worklist.poll();
            Unit last = path.get(path.size() - 1);

            if (last.equals(targetUnit)) {
                resultPaths.add(path);
                continue;
            }

            for (Unit succ : cfg.getSuccsOf(last)) {
                if (path.contains(succ)) continue; // avoid cycles
                if (succ instanceof AssignStmt || succ instanceof InvokeStmt) {
                    List<Unit> newPath = new ArrayList<>(path);
                    newPath.add(succ);
                    worklist.add(newPath);
                }
            }
        }

        return resultPaths;
    }

    static JSONObject extractClassInfo(SootClass sc) {
        JSONObject classInfo = new JSONObject();

        // 类头
        String classHeader = Modifier.toString(sc.getModifiers()) + " class " + sc.getName();
        classInfo.put("class_header", classHeader);

        // 构造函数
        JSONArray constructors = new JSONArray();
        JSONArray otherMethods = new JSONArray();

        for (SootMethod m : sc.getMethods()) {
            String modifier = Modifier.toString(m.getModifiers());
            String signature = m.getSubSignature();  // 不包含类名
            String fullSig = modifier + " " + signature;

            if (m.isConstructor()) {
                constructors.put(fullSig);
            } else {
                otherMethods.put(fullSig);
            }
        }
        classInfo.put("constructors", constructors);
        classInfo.put("other_methods", otherMethods);

        // 字段（key_fields）
        JSONArray fields = new JSONArray();
        for (SootField f : sc.getFields()) {
            String fieldStr = Modifier.toString(f.getModifiers()) + " " +
                    f.getType() + " " + f.getName();
            fields.put(fieldStr);
        }
        classInfo.put("key_fields", fields);

        return classInfo;
    }


    static void loadTargetLines(String lineArg,String otherLineArg) {
        if (otherLineArg != null && !otherLineArg.equalsIgnoreCase("None")) {
            String[] otherParts = otherLineArg.split(",");
            for (String part : otherParts) {
                otherLines.add(Integer.parseInt(part.trim()));
            }
        }

        if (lineArg != null && !lineArg.equalsIgnoreCase("None")) {
            String[] parts = lineArg.split(",");
            for (String part : parts) {
                targetLines.add(Integer.parseInt(part.trim()));
            }
        }
    }

    static Set<Unit> forwardSlice(ExceptionalUnitGraph cfg, Unit start) {
        Set<Unit> visited = new HashSet<>();
        Queue<Unit> queue = new LinkedList<>();
        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            Unit current = queue.poll();
            for (Unit succ : cfg.getSuccsOf(current)) {
                if (!visited.contains(succ)) {
                    visited.add(succ);
                    queue.add(succ);
                }
            }
        }
        visited.remove(start);
        return visited;
    }

    static Set<Unit> backwardSlice(ExceptionalUnitGraph cfg, Unit start) {
        Set<Unit> visited = new HashSet<>();
        Queue<Unit> queue = new LinkedList<>();
        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            Unit current = queue.poll();
            for (Unit pred : cfg.getPredsOf(current)) {
                if (!visited.contains(pred)) {
                    visited.add(pred);
                    queue.add(pred);
                }
            }
        }
        visited.remove(start);
        return visited;
    }

    /**
     * 从测试函数的指定行开始，进行代码切片并返回切片的行号列表
     * @param testClassPath 测试类的路径
     * @param testClassName 测试类的完全限定名
     * @param testMethodName 测试方法名
     * @param startLineNumber 开始切片的行号
     * @param includeForward 是否包含前向切片
     * @param includeBackward 是否包含后向切片
     * @return 包含切片行号的集合
     */
    public static Set<Integer> sliceFromTestLine(String testClassPath, String testClassName,
                                                 String testMethodName, int startLineNumber,
                                                 boolean includeForward, boolean includeBackward) {
        Set<Integer> sliceLines = new HashSet<>();

        try {
            // 初始化Soot
            G.reset();
            Options.v().set_prepend_classpath(true);
            Options.v().set_soot_classpath(testClassPath);
            Options.v().set_src_prec(Options.src_prec_class);
            Options.v().set_process_dir(Collections.singletonList(testClassPath));
            Options.v().set_output_format(Options.output_format_none);
            Options.v().set_whole_program(true);
            Options.v().set_allow_phantom_refs(true);
            Options.v().set_keep_line_number(true);

            // 加载测试类
            SootClass testClass = Scene.v().loadClassAndSupport(testClassName);
            testClass.setApplicationClass();
            Scene.v().loadNecessaryClasses();

            // 查找指定的测试方法
            SootMethod targetMethod = null;
            for (SootMethod method : testClass.getMethods()) {
                if (method.getName().equals(testMethodName)) {
                    targetMethod = method;
                    break;
                }
            }

            if (targetMethod == null) {
                System.err.println("Test method not found: " + testMethodName);
                return sliceLines;
            }

            if (!targetMethod.isConcrete()) {
                System.err.println("Test method is not concrete: " + testMethodName);
                return sliceLines;
            }

            // 获取方法体
            Body body = targetMethod.retrieveActiveBody();
            Chain<Unit> units = body.getUnits();

            // 查找指定行号对应的Unit
            Unit startUnit = null;
            for (Unit unit : units) {
                if (unit.getJavaSourceStartLineNumber() == startLineNumber) {
                    startUnit = unit;
                    break;
                }
            }

            if (startUnit == null) {
                System.err.println("No unit found at line: " + startLineNumber + " in method: " + testMethodName);
                return sliceLines;
            }

            // 构建控制流图
            ExceptionalUnitGraph cfg = new ExceptionalUnitGraph(body);

            // 添加起始行号
            sliceLines.add(startLineNumber);

            // 执行前向切片
            if (includeForward) {
                Set<Unit> forwardSliceUnits = forwardSlice(cfg, startUnit);
                for (Unit unit : forwardSliceUnits) {
                    int lineNumber = unit.getJavaSourceStartLineNumber();
                    if (lineNumber > 0) { // 过滤掉无效行号
                        sliceLines.add(lineNumber);
                    }
                }
            }

            // 执行后向切片
            if (includeBackward) {
                Set<Unit> backwardSliceUnits = backwardSlice(cfg, startUnit);
                for (Unit unit : backwardSliceUnits) {
                    int lineNumber = unit.getJavaSourceStartLineNumber();
                    if (lineNumber > 0) { // 过滤掉无效行号
                        sliceLines.add(lineNumber);
                    }
                }
            }

        } catch (Exception e) {
            System.err.println("Error during slicing: " + e.getMessage());
            e.printStackTrace();
        }

        return sliceLines;
    }

    /**
     * 从测试函数的指定行开始，进行双向代码切片（包含前向和后向切片）
     * @param testClassPath 测试类的路径
     * @param testClassName 测试类的完全限定名
     * @param testMethodName 测试方法名
     * @param startLineNumber 开始切片的行号
     * @return 包含切片行号的集合
     */
    public static Set<Integer> sliceFromTestLine(String testClassPath, String testClassName,
                                                 String testMethodName, int startLineNumber) {
        return sliceFromTestLine(testClassPath, testClassName, testMethodName, startLineNumber, true, true);
    }

    /**
     * 获取测试类中指定方法的详细切片信息（JSON格式）
     * @param testClassPath 测试类的路径
     * @param testClassName 测试类的完全限定名
     * @param testMethodName 测试方法名
     * @param startLineNumber 开始切片的行号
     * @return JSON格式的切片信息
     */
    public static JSONObject getTestMethodSliceInfo(String testClassPath, String testClassName,
                                                    String testMethodName, int startLineNumber) {
        JSONObject result = new JSONObject();

        try {
            // 初始化Soot
            G.reset();
            Options.v().set_prepend_classpath(true);
            Options.v().set_soot_classpath(testClassPath);
            Options.v().set_src_prec(Options.src_prec_class);
            Options.v().set_process_dir(Collections.singletonList(testClassPath));
            Options.v().set_output_format(Options.output_format_none);
            Options.v().set_whole_program(true);
            Options.v().set_allow_phantom_refs(true);
            Options.v().set_keep_line_number(true);

            SootClass testClass = Scene.v().loadClassAndSupport(testClassName);
            testClass.setApplicationClass();
            Scene.v().loadNecessaryClasses();

            // 查找测试方法
            SootMethod targetMethod = null;
            for (SootMethod method : testClass.getMethods()) {
                if (method.getName().equals(testMethodName)) {
                    targetMethod = method;
                    break;
                }
            }

            if (targetMethod == null) {
                result.put("error", "Test method not found: " + testMethodName);
                return result;
            }

            Body body = targetMethod.retrieveActiveBody();
            Chain<Unit> units = body.getUnits();

            // 查找起始Unit
            Unit startUnit = null;
            for (Unit unit : units) {
                if (unit.getJavaSourceStartLineNumber() == startLineNumber) {
                    startUnit = unit;
                    break;
                }
            }

            if (startUnit == null) {
                result.put("error", "No unit found at line: " + startLineNumber);
                return result;
            }

            ExceptionalUnitGraph cfg = new ExceptionalUnitGraph(body);

            // 执行切片
            Set<Unit> forwardSliceUnits = forwardSlice(cfg, startUnit);
            Set<Unit> backwardSliceUnits = backwardSlice(cfg, startUnit);

            // 收集切片行号
            JSONArray forwardLines = new JSONArray();
            for (Unit unit : forwardSliceUnits) {
                int lineNumber = unit.getJavaSourceStartLineNumber();
                if (lineNumber > 0) {
                    forwardLines.put(lineNumber);
                }
            }

            JSONArray backwardLines = new JSONArray();
            for (Unit unit : backwardSliceUnits) {
                int lineNumber = unit.getJavaSourceStartLineNumber();
                if (lineNumber > 0) {
                    backwardLines.put(lineNumber);
                }
            }

            // 获取方法范围
            int minLine = Integer.MAX_VALUE;
            int maxLine = Integer.MIN_VALUE;
            for (Unit unit : units) {
                int line = unit.getJavaSourceStartLineNumber();
                if (line > 0) {
                    minLine = Math.min(minLine, line);
                    maxLine = Math.max(maxLine, line);
                }
            }

            // 构建结果
            result.put("test_class", testClassName);
            result.put("test_method", testMethodName);
            result.put("start_line", startLineNumber);
            result.put("method_signature", targetMethod.getSignature());

            if (minLine <= maxLine) {
                JSONArray methodRange = new JSONArray();
                methodRange.put(minLine);
                methodRange.put(maxLine);
                result.put("method_line_range", methodRange);
            }

            result.put("forward_slice_lines", forwardLines);
            result.put("backward_slice_lines", backwardLines);

            // 合并所有切片行号
            Set<Integer> allSliceLines = new HashSet<>();
            allSliceLines.add(startLineNumber); // 包含起始行
            for (Unit unit : forwardSliceUnits) {
                int lineNumber = unit.getJavaSourceStartLineNumber();
                if (lineNumber > 0) allSliceLines.add(lineNumber);
            }
            for (Unit unit : backwardSliceUnits) {
                int lineNumber = unit.getJavaSourceStartLineNumber();
                if (lineNumber > 0) allSliceLines.add(lineNumber);
            }

            JSONArray allLines = new JSONArray();
            for (Integer line : allSliceLines) {
                allLines.put(line);
            }
            result.put("all_slice_lines", allLines);

        } catch (Exception e) {
            result.put("error", "Error during slicing: " + e.getMessage());
        }

        return result;
    }
}

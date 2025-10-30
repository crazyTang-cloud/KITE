package com.analyzer.model;


public class MethodBoundary {
    private String className;
    private String methodName;
    private String methodSignature;
    private int startLine;
    private int endLine;

    public MethodBoundary(String className, String methodName, String methodSignature,
                          int startLine, int endLine) {
        this.className = className;
        this.methodName = methodName;
        this.methodSignature = methodSignature;
        this.startLine = startLine;
        this.endLine = endLine;
    }

    // Getters and setters
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public String getMethodName() { return methodName; }
    public void setMethodName(String methodName) { this.methodName = methodName; }

    public String getMethodSignature() { return methodSignature; }
    public void setMethodSignature(String methodSignature) { this.methodSignature = methodSignature; }

    public int getStartLine() { return startLine; }
    public void setStartLine(int startLine) { this.startLine = startLine; }

    public int getEndLine() { return endLine; }
    public void setEndLine(int endLine) { this.endLine = endLine; }

    public boolean containsLine(int lineNumber) {
        return lineNumber >= startLine && lineNumber <= endLine;
    }

    @Override
    public String toString() {
        return String.format("MethodBoundary{className='%s', methodName='%s', " +
                        "methodSignature='%s', startLine=%d, endLine=%d}",
                className, methodName, methodSignature, startLine, endLine);
    }
}

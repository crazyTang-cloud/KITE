    public String getStubbingInfo() {
        if (argMismatchStubs.isEmpty() && unusedStubs.isEmpty() && unstubbedCalls.isEmpty()) {
            return "";
        }

        List<String> lines = new LinkedList<String>();
        lines.add("[Mockito] Additional stubbing information (see javadoc for StubbingInfo class):");

        if (!argMismatchStubs.isEmpty()) {
            lines.add("[Mockito]");
            lines.add("[Mockito] Unused stubbing due to argument mismatch (is stubbing correct in the test?):");
            lines.add("[Mockito]");
            for (String info : argMismatchStubs) {
                lines.add(info);
            }
        }

        if (!unusedStubs.isEmpty()) {
            lines.add("[Mockito]");
            lines.add("[Mockito] Unused stubbing (perhaps can be removed from the test?):");
            lines.add("[Mockito]");
            for (String info : unusedStubs) {
                lines.add(info);
            }
        }

        if (!unstubbedCalls.isEmpty()) {
            lines.add("[Mockito]");
            lines.add("[Mockito] Unstubbed method calls (perhaps missing stubbing in the test?):");
            lines.add("[Mockito]");
            for (String info : unstubbedCalls) {
                lines.add(info);
            }
        }
        return join("", lines);
    }
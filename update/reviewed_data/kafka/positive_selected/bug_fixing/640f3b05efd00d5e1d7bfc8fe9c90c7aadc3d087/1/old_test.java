    public void testDefinedTwice() {
        new ConfigDef().define("a", Type.STRING, "docs").define("a", Type.INT, "docs");
    }
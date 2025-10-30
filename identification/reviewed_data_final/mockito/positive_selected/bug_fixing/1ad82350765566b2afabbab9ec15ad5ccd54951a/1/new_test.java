    public void shouldDescribeWithExtraTypeInfo() throws Exception {
        String descStr = new Equals(100).toStringWithType(Integer.class.getSimpleName());

        assertEquals("(Integer) 100", descStr);
    }
    public void testIsSameLocalTime_CalNullNull() {
        assertThrows(IllegalArgumentException.class, () -> DateUtils.isSameLocalTime(null, null));
    }
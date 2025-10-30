    public void testIsSameLocalTime_CalNullNull() {
        assertThrows(NullPointerException.class, () -> DateUtils.isSameLocalTime(null, null));
    }
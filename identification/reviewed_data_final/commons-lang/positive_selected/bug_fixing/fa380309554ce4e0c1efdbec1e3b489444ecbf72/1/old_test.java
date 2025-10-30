    public void testIsSameDay_DateNullNotNull() {
        assertThrows(IllegalArgumentException.class, () -> DateUtils.isSameDay(null, new Date()));
    }
    public void testIsSameDay_DateNullNotNull() {
        assertThrows(NullPointerException.class, () -> DateUtils.isSameDay(null, new Date()));
    }
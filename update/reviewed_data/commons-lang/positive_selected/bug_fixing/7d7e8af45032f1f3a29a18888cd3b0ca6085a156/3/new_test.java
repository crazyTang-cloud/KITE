    public void testGetBoolean() {
        final String key = RandomStringUtils.random(10);
        final String absentKey = RandomStringUtils.random(10);
        assertNull(System.getProperty(absentKey));
        try {
            System.setProperty(key, Boolean.toString(Boolean.TRUE));
            assertEquals(Boolean.TRUE, SystemProperties.getBoolean(key, () -> false));
            assertEquals(Boolean.TRUE, SystemProperties.getBoolean(absentKey, () -> Boolean.TRUE));
            assertEquals(false, SystemProperties.getBoolean(absentKey, () -> false));
            assertEquals(false, SystemProperties.getBoolean(absentKey, null));
        } finally {
            System.clearProperty(key);
        }
    }
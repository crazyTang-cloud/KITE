    public void testAttributeName()
    {
        assertEquals("Plain key not detected", "test", key
                .attributeName("test"));
        assertEquals("Attribute markers not stripped", "dataType", key
                .attributeName(TESTATTR));
        assertNull("Null key not processed", key.attributeName(null));
    }
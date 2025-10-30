    public void testTrimLeft()
    {
        assertEquals("Key was not left trimmed", "test.", key
                .trimLeft(".test."));
        assertEquals("Too much left trimming", "..test.", key
                .trimLeft("..test."));
    }
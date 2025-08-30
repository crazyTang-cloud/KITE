    public void testConstructWarnValueWithAscTimeWarnDate() throws Exception {
        final WarningValue impl = new WarningValue("110 fred \"stale\" \"Sun Nov  6 08:49:37 1994\"");
        Assertions.assertEquals(110, impl.getWarnCode());
        Assertions.assertEquals("fred", impl.getWarnAgent());
        Assertions.assertEquals("\"stale\"", impl.getWarnText());
        final Instant target = DateUtils.parseStandardDate("Sun Nov  6 08:49:37 1994");
        Assertions.assertEquals(target, DateUtils.toInstant(impl.getWarnDate()));
    }
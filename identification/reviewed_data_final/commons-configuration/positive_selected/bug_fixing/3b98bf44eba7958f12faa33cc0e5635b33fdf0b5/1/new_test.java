    public void testRegisterLookup()
    {
        Lookup lookup = EasyMock.createMock(Lookup.class);
        EasyMock.replay(lookup);
        interpolator.registerLookup(TEST_PREFIX, lookup);
        assertSame("New lookup not registered", lookup, interpolator
                .getLookups().get(TEST_PREFIX));
        assertTrue("Not in prefix set",
                interpolator.prefixSet().contains(TEST_PREFIX));
        assertTrue("Default lookups were changed", interpolator
                .getDefaultLookups().isEmpty());
    }
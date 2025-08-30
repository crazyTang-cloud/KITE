    public void testRegisterLookup()
    {
        int cnt = interpolator.prefixSet().size();
        interpolator.registerLookup(TEST_PREFIX, StrLookup.noneLookup());
        assertTrue("New lookup not registered", interpolator.prefixSet()
                .contains(TEST_PREFIX));
        assertEquals("Wrong number of registered lookups", cnt + 1,
                interpolator.prefixSet().size());
        ConfigurationInterpolator int2 = new ConfigurationInterpolator();
        assertFalse("Local registration has global impact", int2.prefixSet()
                .contains(TEST_PREFIX));
    }
    public void testBuildUnconditionalRequestUsesGETMethod()
        throws Exception {
        final ClassicHttpRequest result = impl.buildUnconditionalRequest(request);
        Assert.assertEquals("GET", result.getMethod());
    }
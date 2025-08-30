    public void testMalformedCacheControlMinFreshRequestHeaderCausesUnsuitableEntry() {
        request.addHeader(new BasicHeader("Cache-Control", "min-fresh=foo"));

        responseIsFresh(true);
        contentLengthMatchesActualLength(true);

        replayMocks();

        boolean result = impl.canCachedResponseBeUsed(host, request, entry);

        verifyMocks();

        Assert.assertFalse(result);
    }
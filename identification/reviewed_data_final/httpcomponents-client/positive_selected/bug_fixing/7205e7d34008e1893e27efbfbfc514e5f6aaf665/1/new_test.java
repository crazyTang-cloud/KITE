    public void testGetCacheEntryReturnsVariantIfPresentInCache() throws Exception {

        final String theURI = "theURI";
        final String variantURI = "variantURI";
        extractTheURI(theURI);
        gotCacheHit(theURI, mockCacheEntry);
        cacheEntryHasVariants(true);
        extractVariantURI(variantURI);
        gotCacheHit(variantURI, mockVariantCacheEntry);

        replayMocks();
        HttpCacheEntry result = impl.getCacheEntry(host, mockRequest);
        verifyMocks();
        Assert.assertSame(mockVariantCacheEntry, result);
    }
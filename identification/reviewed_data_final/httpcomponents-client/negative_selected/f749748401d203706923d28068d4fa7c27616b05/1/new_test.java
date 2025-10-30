    public void testStoreInCachePutsNonVariantEntryInPlace() throws Exception {

        final String theURI = "theURI";

        cacheEntryHasVariants(false);
        extractTheURI(theURI);
        putInCache(theURI);

        replayMocks();
        impl.storeInCache(host, mockRequest, mockCacheEntry);
        verifyMocks();
    }
    public void testGetCacheEntryReturnsNullOnCacheMiss() throws Exception {

        final String theURI = "theURI";
        extractTheURI(theURI);
        gotCacheMiss(theURI);

        replayMocks();
        CacheEntry result = impl.getCacheEntry(host, mockRequest);
        verifyMocks();
        Assert.assertNull(result);
    }
    public void testCacheUpdateAddsVariantURIToParentEntry() throws Exception {
        final String variantURI = "variantURI";
        final CacheEntry entry = new CacheEntry();
        copyCacheEntry(entry, variantURI);
        replayMocks();
        impl.doGetUpdatedParentEntry(null, entry, variantURI);
        verifyMocks();
    }
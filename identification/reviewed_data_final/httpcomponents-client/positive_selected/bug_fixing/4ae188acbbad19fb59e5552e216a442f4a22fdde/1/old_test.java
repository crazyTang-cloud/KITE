    public void testCacheUpdateAddsVariantURIToParentEntry() throws Exception {

        final String variantURI = "variantURI";

        final CacheEntry entry = new CacheEntry();

        replayMocks();

        HttpCacheEntry updatedEntry = impl.doGetUpdatedParentEntry(null, entry, variantURI);

        verifyMocks();

        assertTrue(updatedEntry.getVariantURIs().contains(variantURI));
    }
    public void testCacheUpdateAddsVariantURIToParentEntry() throws Exception {

        final String variantURI = "variantURI";

        final CacheEntry entry = new CacheEntry(new Date(), new Date(), HTTP_1_1,
                new Header[] {}, new ByteArrayEntity(new byte[] {}), 200, "OK");

        replayMocks();

        CacheEntry updatedEntry = impl.doGetUpdatedParentEntry(null, entry, variantURI);

        verifyMocks();

        assertTrue(updatedEntry.getVariantURIs().contains(variantURI));
    }
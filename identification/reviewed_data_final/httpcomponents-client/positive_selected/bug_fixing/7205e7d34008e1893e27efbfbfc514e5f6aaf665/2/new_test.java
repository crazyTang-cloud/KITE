    public void testCacheUpdateAddsVariantURIToParentEntry() throws Exception {

        final String variantURI = "variantURI";

        final CacheEntry entry = new CacheEntry(new Date(), new Date(), new OKStatus(),
                new Header[] {}, new ByteArrayEntity(new byte[] {}));

        replayMocks();

        HttpCacheEntry updatedEntry = impl.doGetUpdatedParentEntry(null, entry, variantURI);

        verifyMocks();

        assertTrue(updatedEntry.getVariantURIs().contains(variantURI));
    }
    public void testCacheUpdateAddsVariantURIToParentEntry() throws Exception {
        final String parentKey = "parentKey";
        final String variantKey = "variantKey";
        final String existingVariantKey = "existingVariantKey";
        final Map<String,String> existingVariants = new HashMap<String,String>();
        existingVariants.put(existingVariantKey,existingVariantKey);
        final HttpCacheEntry parent = HttpTestUtils.makeCacheEntry(existingVariants);
        final HttpCacheEntry variant = HttpTestUtils.makeCacheEntry();

        HttpCacheEntry result = impl.doGetUpdatedParentEntry(parentKey, parent, variant, variantKey);
        assertEquals(2, result.getVariantMap().size());
        assertTrue(result.getVariantMap().containsKey(existingVariantKey));
        assertTrue(result.getVariantMap().containsKey(variantKey));
    }
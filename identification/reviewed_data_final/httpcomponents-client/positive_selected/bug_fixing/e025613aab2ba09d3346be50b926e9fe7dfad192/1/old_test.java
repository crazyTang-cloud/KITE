    public void testCacheUpdateAddsVariantURIToParentEntry() throws Exception {
        final String parentKey = "parentKey";
        final String variantKey = "variantKey";
        final String existingVariantKey = "existingVariantKey";
        final Set<String> existingVariants = new HashSet<String>();
        existingVariants.add(existingVariantKey);
        final HttpCacheEntry parent = HttpTestUtils.makeCacheEntry(existingVariants);
        final HttpCacheEntry variant = HttpTestUtils.makeCacheEntry();

        HttpCacheEntry result = impl.doGetUpdatedParentEntry(parentKey, parent, variant, variantKey);
        assertEquals(2, result.getVariantURIs().size());
        assertTrue(result.getVariantURIs().contains(existingVariantKey));
        assertTrue(result.getVariantURIs().contains(variantKey));
    }
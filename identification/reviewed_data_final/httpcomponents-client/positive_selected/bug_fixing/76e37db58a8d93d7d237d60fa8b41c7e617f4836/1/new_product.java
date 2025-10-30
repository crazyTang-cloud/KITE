    protected CacheEntry doGetUpdatedParentEntry(
            CacheEntry existing,
            CacheEntry entry, String variantURI) throws HttpCacheOperationException {
        if (existing != null) {
            return existing.addVariantURI(variantURI);
        } else {
            return entry.addVariantURI(variantURI);
        }
    }
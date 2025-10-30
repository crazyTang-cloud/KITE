    CacheEntry doGetUpdatedParentEntry(
            CacheEntry existing,
            CacheEntry entry, String variantURI) throws HttpCacheOperationException {
        if (existing != null) {
            return existing.copyWithVariant(variantURI);
        } else {
            return entry.copyWithVariant(variantURI);
        }
    }
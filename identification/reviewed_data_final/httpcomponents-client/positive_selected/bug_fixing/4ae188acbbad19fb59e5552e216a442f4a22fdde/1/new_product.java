    HttpCacheEntry doGetUpdatedParentEntry(
            HttpCacheEntry existing,
            HttpCacheEntry entry, String variantURI) {
        if (existing != null) {
            return cacheEntryGenerator.copyWithVariant(existing, variantURI);
        } else {
            return cacheEntryGenerator.copyWithVariant(entry, variantURI);
        }
    }
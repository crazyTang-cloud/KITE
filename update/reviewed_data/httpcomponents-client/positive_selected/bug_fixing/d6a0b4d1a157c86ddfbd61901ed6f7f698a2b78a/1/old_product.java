    HttpCacheEntry doGetUpdatedParentEntry(
            HttpCacheEntry existing,
            HttpCacheEntry entry, String variantURI) throws IOException {
        if (existing != null) {
            return cacheEntryFactory.copyVariant(existing, variantURI);
        } else {
            return cacheEntryFactory.copyVariant(entry, variantURI);
        }
    }
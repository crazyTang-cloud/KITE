    HttpCacheEntry doGetUpdatedParentEntry(
            HttpCacheEntry existing,
            HttpCacheEntry entry, String variantURI) throws HttpCacheOperationException {
        if (existing != null) {
            return HttpCacheEntry.copyWithVariant(existing, variantURI);
        } else {
            return HttpCacheEntry.copyWithVariant(entry, variantURI);
        }
    }
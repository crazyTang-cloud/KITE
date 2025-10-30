    HttpCacheEntry doGetUpdatedParentEntry(
            HttpCacheEntry existing,
            HttpCacheEntry entry, String variantURI) {
        if (existing != null) {
            return HttpCacheEntry.copyWithVariant(existing, variantURI);
        } else {
            return HttpCacheEntry.copyWithVariant(entry, variantURI);
        }
    }
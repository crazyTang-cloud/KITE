    void storeInCache(
            final HttpHost target, final HttpRequest request, final HttpCacheEntry entry) throws ResourceIOException {
        if (entry.hasVariants()) {
            storeVariantEntry(target, request, entry);
        } else {
            storeNonVariantEntry(target, request, entry);
        }
    }
    protected CacheEntry doGetUpdatedParentEntry(
            CacheEntry existing,
            HttpHost target,
            HttpRequest req,
            CacheEntry entry) throws HttpCacheOperationException {

        String variantURI = uriExtractor.getVariantURI(target, req, entry);
        responseCache.putEntry(variantURI, entry);

        if (existing != null) {
            return existing.addVariantURI(variantURI);
        } else {
            return entry.addVariantURI(variantURI);
        }
    }
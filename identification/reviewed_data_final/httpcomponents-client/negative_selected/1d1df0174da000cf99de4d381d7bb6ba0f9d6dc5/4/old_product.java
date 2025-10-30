    protected CacheEntry getCacheEntry(HttpHost target, HttpRequest request) {
        String uri = uriExtractor.getURI(target, request);
        CacheEntry entry = null;
        try {
            entry = responseCache.getEntry(uri);
        } catch (HttpCacheOperationException probablyIgnore) {
            // TODO: do something useful with this exception
        }

        if (entry == null || !entry.hasVariants())
            return entry;

        String variantUri = uriExtractor.getVariantURI(target, request, entry);
        try {
            return responseCache.getEntry(variantUri);
        } catch (HttpCacheOperationException probablyIgnore) {
            return null;
        }
    }
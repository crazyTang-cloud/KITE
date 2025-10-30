    protected void storeInCache(HttpHost target, HttpRequest request, CacheEntry entry) {
        if (entry.hasVariants()) {
            try {
                String uri = uriExtractor.getURI(target, request);
                HttpCacheUpdateCallback<CacheEntry> callback = storeVariantEntry(
                        target, request, entry);
                responseCache.updateCacheEntry(uri, callback);
            } catch (HttpCacheOperationException ex) {
                log.debug("Was unable to PUT/UPDATE an entry into the cache based on the uri provided",
                        ex);
            }
        } else {
            storeNonVariantEntry(target, request, entry);
        }
    }
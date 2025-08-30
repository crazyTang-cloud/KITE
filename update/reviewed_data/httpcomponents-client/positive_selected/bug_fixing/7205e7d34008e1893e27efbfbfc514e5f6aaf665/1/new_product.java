    HttpCacheEntry getCacheEntry(HttpHost target, HttpRequest request) {
        String uri = uriExtractor.getURI(target, request);
        HttpCacheEntry entry = null;
        try {
            entry = responseCache.getEntry(uri);
        } catch (HttpCacheOperationException ex) {
            log.debug("Was unable to get an entry from the cache based on the uri provided", ex);
        }

        if (entry == null || !entry.hasVariants()) {
            return entry;
        }

        String variantUri = uriExtractor.getVariantURI(target, request, entry);
        try {
            return responseCache.getEntry(variantUri);
        } catch (HttpCacheOperationException ex) {
            return null;
        }
    }
    void storeInCache(
            final HttpHost host,
            final HttpRequest request,
            final HttpResponse originResponse,
            final Instant requestSent,
            final Instant responseReceived,
            final String cacheKey,
            final HttpCacheEntry entry) {
        if (entry.hasVariants()) {
            storeVariantEntry(host, request, originResponse, requestSent, responseReceived, cacheKey, entry);
        } else {
            storeEntry(cacheKey, entry);
        }
    }
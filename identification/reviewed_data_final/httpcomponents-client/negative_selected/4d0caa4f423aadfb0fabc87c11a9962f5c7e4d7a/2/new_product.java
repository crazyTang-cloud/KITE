    public void flushCacheEntriesInvalidatedByRequest(
            final HttpHost host,
            final HttpRequest request,
            final Resolver<URI, String> cacheKeyResolver,
            final HttpCacheStorage storage) {
        final String s = HttpCacheSupport.getRequestUri(request, host);
        final URI uri = HttpCacheSupport.normalizeQuietly(s);
        final String cacheKey = uri != null ? cacheKeyResolver.resolve(uri) : s;
        final HttpCacheEntry parent = getEntry(storage, cacheKey);

        if (requestShouldNotBeCached(request) || shouldInvalidateHeadCacheEntry(request, parent)) {
            if (parent != null) {
                if (LOG.isDebugEnabled()) {
                    LOG.debug("Invalidating parent cache entry with key {}", cacheKey);
                }
                for (final String variantURI : parent.getVariantMap().values()) {
                    removeEntry(storage, variantURI);
                }
                removeEntry(storage, cacheKey);
            }
            if (uri != null) {
                if (LOG.isWarnEnabled()) {
                    LOG.warn("{} is not a valid URI", s);
                }
                final Header clHdr = request.getFirstHeader("Content-Location");
                if (clHdr != null) {
                    final URI contentLocation = HttpCacheSupport.normalizeQuietly(clHdr.getValue());
                    if (contentLocation != null) {
                        if (!flushAbsoluteUriFromSameHost(uri, contentLocation, cacheKeyResolver, storage)) {
                            flushRelativeUriFromSameHost(uri, contentLocation, cacheKeyResolver, storage);
                        }
                    }
                }
                final Header lHdr = request.getFirstHeader("Location");
                if (lHdr != null) {
                    final URI location = HttpCacheSupport.normalizeQuietly(lHdr.getValue());
                    if (location != null) {
                        flushAbsoluteUriFromSameHost(uri, location, cacheKeyResolver, storage);
                    }
                }
            }
        }
    }
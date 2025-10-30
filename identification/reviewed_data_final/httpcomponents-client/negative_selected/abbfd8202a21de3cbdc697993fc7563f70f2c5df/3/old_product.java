    public void flushCacheEntriesFor(final HttpHost host, final HttpRequest request) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("Flush cache entries: {}; {}", host, new RequestLine(request));
        }
        if (!Method.isSafe(request.getMethod())) {
            final String cacheKey = cacheKeyGenerator.generateKey(host, request);
            try {
                storage.removeEntry(cacheKey);
            } catch (final ResourceIOException ex) {
                if (LOG.isWarnEnabled()) {
                    LOG.warn("I/O error removing cache entry with key {}", cacheKey);
                }
            }
        }
    }
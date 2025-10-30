    public HttpCacheEntry getCacheEntry(final HttpHost host, final HttpRequest request) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("Get cache entry: {}; {}", host, new RequestLine(request));
        }
        final String cacheKey = cacheKeyGenerator.generateKey(host, request);
        final HttpCacheEntry root;
        try {
            root = storage.getEntry(cacheKey);
        } catch (final ResourceIOException ex) {
            if (LOG.isWarnEnabled()) {
                LOG.warn("I/O error retrieving cache entry with key {}", cacheKey);
            }
            return null;
        }
        if (root == null) {
            return null;
        }
        if (root.isVariantRoot()) {
            final String variantKey = cacheKeyGenerator.generateVariantKey(request, root);
            final String variantCacheKey = root.getVariantMap().get(variantKey);
            if (variantCacheKey != null) {
                try {
                    return storage.getEntry(variantCacheKey);
                } catch (final ResourceIOException ex) {
                    if (LOG.isWarnEnabled()) {
                        LOG.warn("I/O error retrieving cache entry with key {}", variantCacheKey);
                    }
                }
            }
            return null;
        } else {
            return root;
        }
    }
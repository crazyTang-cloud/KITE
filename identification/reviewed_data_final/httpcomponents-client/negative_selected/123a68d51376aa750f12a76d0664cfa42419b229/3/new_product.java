    public void flushCacheEntriesFor(final HttpHost host, final HttpRequest request) throws ResourceIOException {
        if (!StandardMethods.isSafe(request.getMethod())) {
            final String uri = cacheKeyGenerator.generateKey(host, request);
            storage.removeEntry(uri);
        }
    }
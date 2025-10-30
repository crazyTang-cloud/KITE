    public void flushCacheEntriesFor(final HttpHost host, final HttpRequest request) throws ResourceIOException {
        if (!StandardMethods.isSafe(request.getMethod())) {
            final String uri = uriExtractor.generateKey(host, request);
            storage.removeEntry(uri);
        }
    }
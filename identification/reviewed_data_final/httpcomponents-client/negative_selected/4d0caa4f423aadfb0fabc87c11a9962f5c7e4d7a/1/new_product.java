    public void flushCacheEntriesInvalidatedByExchange(
            final HttpHost host,
            final HttpRequest request,
            final HttpResponse response,
            final Resolver<URI, String> cacheKeyResolver,
            final HttpCacheStorage storage) {
        final int status = response.getCode();
        if (status < 200 || status > 299) {
            return;
        }
        final String s = HttpCacheSupport.getRequestUri(request, host);
        final URI uri = HttpCacheSupport.normalizeQuietly(s);
        if (uri == null) {
            return;
        }
        final URI contentLocation = getContentLocationURI(uri, response);
        if (contentLocation != null && isSameHost(uri, contentLocation)) {
            flushLocationCacheEntry(response, contentLocation, storage, cacheKeyResolver);
        }
        final URI location = getLocationURI(uri, response);
        if (location != null && isSameHost(uri, location)) {
            flushLocationCacheEntry(response, location, storage, cacheKeyResolver);
        }
    }
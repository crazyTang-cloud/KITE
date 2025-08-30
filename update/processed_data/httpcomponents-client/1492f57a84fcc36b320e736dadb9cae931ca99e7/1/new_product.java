    public HttpCacheEntry createUpdated(
            final Instant requestInstant,
            final Instant responseInstant,
            final HttpHost host,
            final HttpRequest request,
            final HttpResponse response,
            final HttpCacheEntry entry) {
        Args.notNull(requestInstant, "Request instant");
        Args.notNull(responseInstant, "Response instant");
        Args.notNull(response, "Origin response");
        Args.check(response.getCode() == HttpStatus.SC_NOT_MODIFIED,
                "Response must have 304 status code");
        Args.notNull(entry, "Cache entry");
        if (HttpCacheEntry.isNewer(entry, response)) {
            return entry;
        }
        final String s = CacheKeyGenerator.getRequestUri(host, request);
        final URI uri = CacheKeyGenerator.normalize(s);
        final HeaderGroup requestHeaders = filterHopByHopHeaders(request);
        final HeaderGroup mergedHeaders = mergeHeaders(entry, response);
        return new HttpCacheEntry(
                requestInstant,
                responseInstant,
                request.getMethod(),
                uri.toASCIIString(),
                requestHeaders,
                entry.getStatus(),
                mergedHeaders,
                entry.getResource(),
                null);
    }
    public HttpCacheEntry create(final Instant requestInstant,
                                 final Instant responseInstant,
                                 final HttpHost host,
                                 final HttpRequest request,
                                 final HttpResponse response,
                                 final Resource resource) {
        Args.notNull(requestInstant, "Request instant");
        Args.notNull(responseInstant, "Response instant");
        Args.notNull(host, "Host");
        Args.notNull(request, "Request");
        Args.notNull(response, "Origin response");
        final String requestUri = normalizeRequestUri(host, request);
        final HeaderGroup requestHeaders = filterHopByHopHeaders(request);
        final HeaderGroup responseHeaders = filterHopByHopHeaders(response);
        ensureDate(responseHeaders, responseInstant);
        return new HttpCacheEntry(
                requestInstant,
                responseInstant,
                request.getMethod(),
                requestUri,
                requestHeaders,
                response.getCode(),
                responseHeaders,
                resource,
                null);
    }
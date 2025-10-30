    protected HttpResponse handleBackendResponse(HttpHost target, HttpRequest request,
                                                 Date requestDate, Date responseDate, HttpResponse backendResponse) throws IOException {

        LOG.debug("CLIENT: Handling Backend response.");
        responseCompliance.ensureProtocolCompliance(request, backendResponse);

        boolean cacheable = responseCachingPolicy.isResponseCacheable(request, backendResponse);

        if (cacheable) {

            SizeLimitedResponseReader responseReader = getResponseReader(backendResponse);

            if (responseReader.isResponseTooLarge()) {
                return responseReader.getReconstructedResponse();
            }

            CacheEntry entry = cacheEntryGenerator.generateEntry(requestDate, responseDate,
                                                                 backendResponse, responseReader.getResponseBytes());
            storeInCache(target, request, entry);
            return responseGenerator.generateResponse(entry);
        }

        String uri = uriExtractor.getURI(target, request);
        try {
            responseCache.removeEntry(uri);
        } catch (HttpCacheOperationException coe) {
            LOG.warn("Cache: Was unable to remove an entry from the cache based on the uri provided.", coe);
            // TODO: track failed state
        }
        return backendResponse;
    }
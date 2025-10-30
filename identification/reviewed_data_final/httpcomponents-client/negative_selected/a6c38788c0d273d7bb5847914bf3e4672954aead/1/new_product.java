    public synchronized void revalidateCacheEntry(HttpHost target,
            HttpRequest request, HttpContext context, HttpCacheEntry entry) {
        // getVariantURI will fall back on getURI if no variants exist
        String uri = cacheKeyGenerator.getVariantURI(target, request, entry);
        
        if (!queued.contains(uri)) {
            AsynchronousValidationRequest revalidationRequest =
                new AsynchronousValidationRequest(this, cachingClient, target,
                        request, context, entry, uri);

            try {
                executor.execute(revalidationRequest);
                queued.add(uri);
            } catch (RejectedExecutionException ree) {
                log.debug("Revalidation for [" + uri + "] not scheduled: " + ree);
            }
        }
    }
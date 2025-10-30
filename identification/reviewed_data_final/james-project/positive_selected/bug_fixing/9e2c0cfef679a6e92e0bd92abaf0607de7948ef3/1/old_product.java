    public Mono<BlobId> save(InputStream data, long contentLength) {
        try {
            return saveToCurrentFallbackIfFails(
                Mono.defer(() -> currentBlobStore.save(data, contentLength)),
                () -> Mono.defer(() -> legacyBlobStore.save(data, contentLength)));
        } catch (Exception e) {
            LOGGER.error("exception directly happens while saving InputStream data, fall back to legacy blob store", e);
            return legacyBlobStore.save(data, contentLength);
        }
    }
    public Mono<BlobId> save(InputStream data) {
        try {
            return saveToCurrentFallbackIfFails(
                Mono.defer(() -> currentBlobStore.save(data)),
                () -> Mono.defer(() -> legacyBlobStore.save(data)));
        } catch (Exception e) {
            LOGGER.error("exception directly happens while saving InputStream data, fall back to legacy blob store", e);
            return legacyBlobStore.save(data);
        }
    }
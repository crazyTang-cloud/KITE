    public Mono<BlobId> save(BucketName bucketName, InputStream data) {
        try {
            return saveToCurrentFallbackIfFails(
                Mono.defer(() -> currentBlobStore.save(bucketName, data)),
                () -> Mono.defer(() -> legacyBlobStore.save(bucketName, data)));
        } catch (Exception e) {
            LOGGER.error("exception directly happens while saving InputStream data, fall back to legacy blob store", e);
            return legacyBlobStore.save(bucketName, data);
        }
    }
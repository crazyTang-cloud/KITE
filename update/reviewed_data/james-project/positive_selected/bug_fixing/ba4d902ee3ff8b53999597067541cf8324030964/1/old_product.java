    public CompletableFuture<BlobId> save(InputStream data) {
        try {
            return saveToCurrentFallbackIfFails(
                currentBlobStore.save(data),
                () -> legacyBlobStore.save(data));
        } catch (Exception e) {
            LOGGER.error("exception directly happens while saving InputStream data, fall back to legacy blob store", e);
            return legacyBlobStore.save(data);
        }
    }
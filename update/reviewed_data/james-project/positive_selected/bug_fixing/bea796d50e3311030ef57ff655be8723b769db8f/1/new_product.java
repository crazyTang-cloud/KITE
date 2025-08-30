    public Mono<BlobId> save(BucketName bucketName, InputStream data, StoragePolicy storagePolicy) {
        try {
            return saveToCurrentFallbackIfFails(bucketName, data, storagePolicy,
                currentBlobStore::save,
                legacyBlobStore::save);
        } catch (Exception e) {
            LOGGER.error("exception directly happens while saving InputStream data, fall back to legacy blob store", e);
            return legacyBlobStore.save(bucketName, data, storagePolicy);
        }
    }
    public CompletableFuture<Optional<BlobId>> save(byte[] data) {
        if (data == null) {
            return CompletableFuture.completedFuture(Optional.empty());
        }
        BlobId blobId = BlobId.forPayload(data);
        return saveBlobParts(data, blobId)
            .thenCompose(numberOfChunk-> saveBlobPartsReferences(blobId, numberOfChunk))
            .thenApply(any -> Optional.of(blobId));
    }
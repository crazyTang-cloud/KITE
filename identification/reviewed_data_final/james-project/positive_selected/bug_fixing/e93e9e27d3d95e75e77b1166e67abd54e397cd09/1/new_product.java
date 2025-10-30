    public CompletableFuture<BlobId> save(byte[] data) {
        Preconditions.checkNotNull(data);

        BlobId blobId = BlobId.forPayload(data);
        return saveBlobParts(data, blobId)
            .thenCompose(numberOfChunk-> saveBlobPartsReferences(blobId, numberOfChunk))
            .thenApply(any -> blobId);
    }
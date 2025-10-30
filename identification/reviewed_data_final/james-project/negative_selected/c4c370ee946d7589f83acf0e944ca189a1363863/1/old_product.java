    public CompletableFuture<BlobId> save(byte[] data) {
        Preconditions.checkNotNull(data);

        CassandraBlobId blobId = CassandraBlobId.forPayload(data);
        return saveBlobParts(data, blobId)
            .thenCompose(numberOfChunk -> saveBlobPartsReferences(blobId, numberOfChunk))
            .thenApply(any -> blobId);
    }
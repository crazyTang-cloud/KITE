    public Mono<byte[]> readBytes(BlobId blobId) {
        return Mono.fromCallable(() -> IOUtils.toByteArray(read(blobId)));
    }
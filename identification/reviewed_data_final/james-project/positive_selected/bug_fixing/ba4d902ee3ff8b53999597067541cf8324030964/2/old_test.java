    void readBytesShouldNotCompleteWhenDoesNotAwait() {
        BlobId blobId = testee().save(BIG_STRING.getBytes(StandardCharsets.UTF_8)).join();
        CompletableFuture<byte[]> resultFuture = testee.readBytes(blobId);
        assertThat(resultFuture)
            .isNotCompleted();
    }
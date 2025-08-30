    void saveInputStreamShouldWriteToCurrent() {
        BlobId blobId = unionBlobStore.save(BucketName.DEFAULT, new ByteArrayInputStream(BLOB_CONTENT)).block();

        assertThat(currentBlobStore.readBytes(blobId).block())
            .isEqualTo(BLOB_CONTENT);
    }
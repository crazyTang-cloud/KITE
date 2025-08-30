    void saveInputStreamShouldWriteToCurrent() {
        BlobId blobId = unionBlobStore.save(new ByteArrayInputStream(BLOB_CONTENT), BLOB_CONTENT.length).block();

        assertThat(currentBlobStore.readBytes(blobId).block())
            .isEqualTo(BLOB_CONTENT);
    }
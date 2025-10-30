    void saveInputStreamShouldWriteToCurrent() throws Exception {
        BlobId blobId = unionBlobStore.save(new ByteArrayInputStream(BLOB_CONTENT)).get();

        assertThat(currentBlobStore.readBytes(blobId).get())
            .isEqualTo(BLOB_CONTENT);
    }
    void deleteContainerShouldDeleteSwiftContainer() {
        objectStorageBlobsDAO.deleteContainer();
        assertThat(blobStore.containerExists(bucketName.asString()))
            .isFalse();
    }
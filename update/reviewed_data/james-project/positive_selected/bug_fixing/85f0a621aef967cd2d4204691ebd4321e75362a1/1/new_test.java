    void deleteContainerShouldDeleteSwiftContainer() {
        objectStorageBlobsDAO.deleteContainer(bucketName);
        assertThat(blobStore.containerExists(bucketName.asString()))
            .isFalse();
    }
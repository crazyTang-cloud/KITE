    public void saveShouldSaveEmptyData() throws Exception {
        Optional<BlobId> blobId = testee.save(new byte[]{}).join();

        byte[] bytes = testee.read(blobId.get()).join();

        assertThat(blobId).isPresent();
        assertThat(new String(bytes, Charsets.UTF_8)).isEmpty();
    }
    public void saveShouldSaveEmptyData() throws Exception {
        BlobId blobId = testee.save(new byte[]{}).join();

        byte[] bytes = testee.read(blobId).join();

        assertThat(new String(bytes, Charsets.UTF_8)).isEmpty();
    }
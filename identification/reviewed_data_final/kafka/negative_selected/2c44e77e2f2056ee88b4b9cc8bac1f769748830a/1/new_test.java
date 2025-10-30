    public void testMetadataUpdateAfterClose() {
        metadata.close();
        metadata.update(emptyMetadataResponse(), 1000);
    }
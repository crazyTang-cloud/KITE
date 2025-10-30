    public void shouldNotRegisterStoreWithoutMetadata() {
        EasyMock.replay(stateManager, storeMetadata);

        assertThrows(IllegalStateException.class, () ->
            changelogReader.register(new TopicPartition("ChangelogWithoutStoreMetadata", 0), stateManager));
    }
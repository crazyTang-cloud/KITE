    public void shouldRestoreAllMessagesFromBeginningWhenCheckpointNull() {
        final int messages = 10;
        setupConsumer(messages, topicPartition);
        changelogReader.register(new StateRestorer(topicPartition, restoreListener, null, Long.MAX_VALUE, true,
                                                   "storeName"));
        changelogReader.restore(active);
        assertThat(callback.restored.size(), equalTo(messages));
    }
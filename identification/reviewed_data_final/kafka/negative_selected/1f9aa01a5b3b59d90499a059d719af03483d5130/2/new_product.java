    public void checkpoint(final Map<TopicPartition, Long> checkpointableOffsets) {
        this.checkpointableOffsets.putAll(changelogReader.restoredOffsets());
        log.trace("Checkpointable offsets updated with restored offsets: {}", this.checkpointableOffsets);
        for (final StateStore store : stores.values()) {
            final String storeName = store.name();
            // only checkpoint the offset to the offsets file if
            // it is persistent AND changelog enabled
            if (store.persistent() && storeToChangelogTopic.containsKey(storeName)) {
                final String changelogTopic = storeToChangelogTopic.get(storeName);
                final TopicPartition topicPartition = new TopicPartition(changelogTopic, getPartition(storeName));
                if (checkpointableOffsets.containsKey(topicPartition)) {
                    // store the last offset + 1 (the log position after restoration)
                    this.checkpointableOffsets.put(topicPartition, checkpointableOffsets.get(topicPartition) + 1);
                } else if (standbyRestoredOffsets.containsKey(topicPartition)) {
                    this.checkpointableOffsets.put(topicPartition, standbyRestoredOffsets.get(topicPartition));
                }
            }
        }

        log.trace("Checkpointable offsets updated with active acked offsets: {}", this.checkpointableOffsets);

        // write the checkpoint file before closing
        if (checkpoint == null) {
            checkpoint = new OffsetCheckpoint(new File(baseDir, CHECKPOINT_FILE_NAME));
        }

        log.trace("Writing checkpoint: {}", this.checkpointableOffsets);
        try {
            checkpoint.write(this.checkpointableOffsets);
        } catch (final IOException e) {
            log.warn("Failed to write offset checkpoint file to [{}]", checkpoint, e);
        }
    }
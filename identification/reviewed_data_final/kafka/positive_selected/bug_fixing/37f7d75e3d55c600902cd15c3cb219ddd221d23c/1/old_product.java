    public void register(StateStore store, RestoreFunc restoreFunc) {
        if (store.name().equals(CHECKPOINT_FILE_NAME))
            throw new IllegalArgumentException("Illegal store name: " + CHECKPOINT_FILE_NAME);

        if (this.stores.containsKey(store.name()))
            throw new IllegalArgumentException("Store " + store.name() + " has already been registered.");

        // ---- register the store ---- //

        // check that the underlying change log topic exist or not
        if (restoreConsumer.listTopics().containsKey(store.name())) {
            boolean partitionNotFound = true;
            for (PartitionInfo partitionInfo : restoreConsumer.partitionsFor(store.name())) {
                if (partitionInfo.partition() == id) {
                    partitionNotFound = false;
                    break;
                }
            }

            if (partitionNotFound)
                throw new IllegalStateException("Store " + store.name() + "'s change log does not contain the partition for group " + id);

        } else {
            throw new IllegalStateException("Change log topic for store " + store.name() + " does not exist yet");
        }

        this.stores.put(store.name(), store);

        // ---- try to restore the state from change-log ---- //

        // subscribe to the store's partition
        TopicPartition storePartition = new TopicPartition(store.name(), id);
        if (!restoreConsumer.subscription().isEmpty()) {
            throw new IllegalStateException("Restore consumer should have not subscribed to any partitions beforehand");
        }
        restoreConsumer.assign(Collections.singletonList(storePartition));

        // calculate the end offset of the partition
        // TODO: this is a bit hacky to first seek then position to get the end offset
        restoreConsumer.seekToEnd(storePartition);
        long endOffset = restoreConsumer.position(storePartition);

        // load the previously flushed state and restore from the checkpointed offset of the change log
        // if it exists in the offset file; restore the state from the beginning of the change log otherwise
        if (checkpointedOffsets.containsKey(storePartition)) {
            restoreConsumer.seek(storePartition, checkpointedOffsets.get(storePartition));
        } else {
            // TODO: in this case, we need to ignore the preciously flushed state
            restoreConsumer.seekToBeginning(storePartition);
        }

        // restore its state from changelog records; while restoring the log end offset
        // should not change since it is only written by this thread.
        while (true) {
            for (ConsumerRecord<byte[], byte[]> record : restoreConsumer.poll(100).records(storePartition)) {
                restoreFunc.apply(record.key(), record.value());
            }

            if (restoreConsumer.position(storePartition) == endOffset) {
                break;
            } else if (restoreConsumer.position(storePartition) > endOffset) {
                throw new IllegalStateException("Log end offset should not change while restoring");
            }
        }

        // record the restored offset for its change log partition
        long newOffset = restoreConsumer.position(storePartition);
        restoredOffsets.put(storePartition, newOffset);

        // un-assign the change log partition
        restoreConsumer.assign(Collections.<TopicPartition>emptyList());
    }
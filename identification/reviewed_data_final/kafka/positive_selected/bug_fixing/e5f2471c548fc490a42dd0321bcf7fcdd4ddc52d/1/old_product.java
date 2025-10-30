    public void register(final StateStore store,
                         final boolean ignored,
                         final StateRestoreCallback stateRestoreCallback) {

        if (stores.containsKey(store.name())) {
            throw new IllegalArgumentException(String.format("Global Store %s has already been registered", store.name()));
        }

        if (!globalStoreNames.contains(store.name())) {
            throw new IllegalArgumentException(String.format("Trying to register store %s that is not a known global store", store.name()));
        }

        if (stateRestoreCallback == null) {
            throw new IllegalArgumentException(String.format("The stateRestoreCallback provided for store %s was null", store.name()));
        }

        log.info("Restoring state for global store {}", store.name());
        final List<TopicPartition> topicPartitions = topicPartitionsForStore(store);
        final Map<TopicPartition, Long> highWatermarks = consumer.endOffsets(topicPartitions);
        try {
            restoreState(stateRestoreCallback, topicPartitions, highWatermarks, store.name());
            stores.put(store.name(), store);
        } finally {
            consumer.assign(Collections.<TopicPartition>emptyList());
        }

    }
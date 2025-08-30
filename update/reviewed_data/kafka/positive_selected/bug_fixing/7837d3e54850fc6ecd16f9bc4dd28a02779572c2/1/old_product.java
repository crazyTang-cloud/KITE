    public void makeReady(final InternalTopicConfig topic, int numPartitions) {

        Map<InternalTopicConfig, Integer> topics = new HashMap<>();
        topics.put(topic, numPartitions);
        for (int i = 0; i < MAX_TOPIC_READY_TRY; i++) {
            try {
                Collection<MetadataResponse.TopicMetadata> topicsMetadata = streamsKafkaClient.fetchTopicsMetadata();
                validateTopicPartitons(topics, topicsMetadata);
                Map<InternalTopicConfig, Integer> topicsToBeCreated = filterExistingTopics(topics, topicsMetadata);
                streamsKafkaClient.createTopics(topicsToBeCreated, replicationFactor, windowChangeLogAdditionalRetention);
                return;
            } catch (StreamsException ex) {
                log.warn("Could not create internal topics: " + ex.getMessage() + ". Retry #" + i);
            }
        }
        throw new StreamsException("Could not create internal topics.");
    }
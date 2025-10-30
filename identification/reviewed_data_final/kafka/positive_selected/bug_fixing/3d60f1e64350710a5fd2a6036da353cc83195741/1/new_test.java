    public void testGetTopicMetadataInvalidTopic() {
        client.prepareResponse(newMetadataResponse(topicName, Errors.INVALID_TOPIC_EXCEPTION));
        fetcher.getTopicMetadata(
            new MetadataRequest.Builder(Collections.singletonList(topicName)), 5000L);
    }
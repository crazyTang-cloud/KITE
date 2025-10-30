    public synchronized final TopologyBuilder addInternalTopic(final String topicName) {
        Objects.requireNonNull(topicName, "topicName can't be null");
        this.internalTopicNames.add(topicName);

        return this;
    }
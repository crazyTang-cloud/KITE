    public void shouldThrowKafkaExceptionIfStreamThreadNotConfigured() {
        partitionAssignor.configure(Collections.singletonMap(StreamsConfig.NUM_STANDBY_REPLICAS_CONFIG, 1));
    }
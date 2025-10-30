    public void closeClean(final Map<TopicPartition, Long> checkpoint) {
        close(true, checkpoint);

        log.info("Closed clean");
    }
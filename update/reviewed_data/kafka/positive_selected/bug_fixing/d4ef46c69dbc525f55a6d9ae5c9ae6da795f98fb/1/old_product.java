    public Map<TopicPartition, Long> prepareCloseClean() {
        final Map<TopicPartition, Long> checkpoint = prepareClose(true);

        log.info("Prepared clean close");

        return checkpoint;
    }
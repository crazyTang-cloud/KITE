    public boolean joinConsumerGroupAndStart() {
        String topicsStr = taskProps.get(SinkTask.TOPICS_CONFIG);
        if (topicsStr == null || topicsStr.isEmpty())
            throw new ConnectException("Sink tasks require a list of topics.");
        String[] topics = topicsStr.split(",");
        log.debug("Task {} subscribing to topics {}", id, topics);
        consumer.subscribe(Arrays.asList(topics), new HandleRebalance());

        // Ensure we're in the group so that if start() wants to rewind offsets, it will have an assignment of partitions
        // to work with. Any rewinding will be handled immediately when polling starts.
        try {
            consumer.poll(0);
        } catch (WakeupException e) {
            log.error("Sink task {} was stopped before completing join group. Task initialization and start is being skipped", this);
            return false;
        }
        task.initialize(context);
        task.start(taskProps);
        log.info("Sink task {} finished initialization and start", this);
        started = true;
        return true;
    }
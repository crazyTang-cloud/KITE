    protected void initializeAndStart() {
        String topicsStr = taskConfig.get(SinkTask.TOPICS_CONFIG);
        if (topicsStr == null || topicsStr.isEmpty())
            throw new ConnectException("Sink tasks require a list of topics.");
        String[] topics = topicsStr.split(",");
        consumer.subscribe(Arrays.asList(topics), new HandleRebalance());
        log.debug("{} Initializing and starting task for topics {}", this, topics);
        task.initialize(context);
        task.start(taskConfig);
        log.info("{} Sink task finished initialization and start", this);
    }
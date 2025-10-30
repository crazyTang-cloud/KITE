    public synchronized void start() {
        log.debug("Starting Kafka Stream process");

        if (state == StreamsState.created) {
            for (final StreamThread thread : threads) {
                thread.start();
            }
            state = StreamsState.running;
            log.info("Started Kafka Stream process");
        } else if (state == StreamsState.running) {
            throw new IllegalStateException("This process was already started.");
        } else {
            throw new IllegalStateException("Cannot restart after closing.");
        }
    }
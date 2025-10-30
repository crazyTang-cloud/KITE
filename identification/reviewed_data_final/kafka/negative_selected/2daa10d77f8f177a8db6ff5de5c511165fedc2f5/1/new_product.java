    public void cleanUp() {
        if (state == StreamsState.running) {
            throw new IllegalStateException("Cannot clean up while running.");
        }

        final String appId = config.getString(StreamsConfig.APPLICATION_ID_CONFIG);
        final String stateDir = config.getString(StreamsConfig.STATE_DIR_CONFIG);

        final String localApplicationDir = stateDir + File.separator + appId;
        log.debug("Removing local Kafka Streams application data in {} for application {}",
            localApplicationDir,
            appId);

        final StateDirectory stateDirectory = new StateDirectory(appId, stateDir);
        stateDirectory.cleanRemovedTasks();
    }
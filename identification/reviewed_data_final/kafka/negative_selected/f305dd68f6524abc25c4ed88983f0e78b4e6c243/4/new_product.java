    public boolean initialize() {
        log.debug("Initializing");
        initializeStateStores();
        initTopology();
        processorContext.initialized();
        taskInitialized = true;
        return topology.stateStores().isEmpty();
    }
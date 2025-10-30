    public boolean initialize() {
        log.debug("{} Initializing", logPrefix);
        initializeStateStores();
        initTopology();
        processorContext.initialized();
        taskInitialized = true;
        return topology.stateStores().isEmpty();
    }
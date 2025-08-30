    private StreamThread createStreamThread(final String clientId, final StreamsConfig config, final boolean eosEnabled) {
        if (eosEnabled) {
            clientSupplier.setApplicationIdForProducer(applicationId);
        }

        return StreamThread.create(internalTopologyBuilder,
                                   config,
                                   clientSupplier,
                                   clientSupplier.getAdminClient(config.getAdminConfigs(clientId)),
                                   processId,
                                   clientId,
                                   metrics,
                                   mockTime,
                                   streamsMetadataState,
                                   0,
                                   stateDirectory,
                                   new MockStateRestoreListener());
    }
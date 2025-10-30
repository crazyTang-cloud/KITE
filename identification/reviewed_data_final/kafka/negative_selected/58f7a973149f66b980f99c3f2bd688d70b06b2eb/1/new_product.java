    public void configure(final Map<String, ?> configs) {
        final AssignorConfiguration assignorConfiguration = new AssignorConfiguration(configs);

        logPrefix = assignorConfiguration.logPrefix();
        log = new LogContext(logPrefix).logger(getClass());
        usedSubscriptionMetadataVersion = assignorConfiguration
            .configuredMetadataVersion(usedSubscriptionMetadataVersion);
        taskManager = assignorConfiguration.getTaskManager();
        streamsMetadataState = assignorConfiguration.getStreamsMetadataState();
        assignmentErrorCode = assignorConfiguration.getAssignmentErrorCode(configs);
        nextScheduledRebalanceMs = assignorConfiguration.getNextScheduledRebalanceMs(configs);
        time = assignorConfiguration.getTime(configs);
        assignmentConfigs = assignorConfiguration.getAssignmentConfigs();
        partitionGrouper = assignorConfiguration.getPartitionGrouper();
        userEndPoint = assignorConfiguration.getUserEndPoint();
        adminClient = assignorConfiguration.getAdminClient();
        adminClientTimeout = assignorConfiguration.getAdminClientTimeout();
        internalTopicManager = assignorConfiguration.getInternalTopicManager();
        copartitionedTopicsEnforcer = assignorConfiguration.getCopartitionedTopicsEnforcer();
        rebalanceProtocol = assignorConfiguration.rebalanceProtocol();
        taskAssignorSupplier = assignorConfiguration::getTaskAssignor;
    }
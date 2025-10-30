    public void onAssignment(final Assignment assignment, final ConsumerGroupMetadata metadata) {
        final List<TopicPartition> partitions = new ArrayList<>(assignment.partitions());
        partitions.sort(PARTITION_COMPARATOR);

        final AssignmentInfo info = AssignmentInfo.decode(assignment.userData());
        if (info.errCode() != Error.NONE.code) {
            // set flag to shutdown streams app
            assignmentErrorCode.set(info.errCode());
            return;
        }
        final int receivedAssignmentMetadataVersion = info.version();
        final int leaderSupportedVersion = info.latestSupportedVersion();

        if (receivedAssignmentMetadataVersion > usedSubscriptionMetadataVersion) {
            throw new IllegalStateException("Sent a version " + usedSubscriptionMetadataVersion
                + " subscription but got an assignment with higher version " + receivedAssignmentMetadataVersion + ".");
        }

        if (receivedAssignmentMetadataVersion < usedSubscriptionMetadataVersion
            && receivedAssignmentMetadataVersion >= EARLIEST_PROBEABLE_VERSION) {

            if (receivedAssignmentMetadataVersion == leaderSupportedVersion) {
                log.info("Sent a version {} subscription and got version {} assignment back (successful version probing). " +
                        "Downgrading subscription metadata to received version and trigger new rebalance.",
                    usedSubscriptionMetadataVersion,
                    receivedAssignmentMetadataVersion);
                usedSubscriptionMetadataVersion = receivedAssignmentMetadataVersion;
            } else {
                log.info("Sent a version {} subscription and got version {} assignment back (successful version probing). " +
                    "Setting subscription metadata to leaders supported version {} and trigger new rebalance.",
                    usedSubscriptionMetadataVersion,
                    receivedAssignmentMetadataVersion,
                    leaderSupportedVersion);
                usedSubscriptionMetadataVersion = leaderSupportedVersion;
            }

            assignmentErrorCode.set(Error.VERSION_PROBING.code);
            return;
        }

        // version 1 field
        final Map<TaskId, Set<TopicPartition>> activeTasks = new HashMap<>();
        // version 2 fields
        final Map<TopicPartition, PartitionInfo> topicToPartitionInfo = new HashMap<>();
        final Map<HostInfo, Set<TopicPartition>> partitionsByHost;

        switch (receivedAssignmentMetadataVersion) {
            case VERSION_ONE:
                processVersionOneAssignment(info, partitions, activeTasks);
                partitionsByHost = Collections.emptyMap();
                break;
            case VERSION_TWO:
                processVersionTwoAssignment(info, partitions, activeTasks, topicToPartitionInfo);
                partitionsByHost = info.partitionsByHost();
                break;
            case VERSION_THREE:
                if (leaderSupportedVersion > usedSubscriptionMetadataVersion) {
                    log.info("Sent a version {} subscription and group leader's latest supported version is {}. " +
                        "Upgrading subscription metadata version to {} for next rebalance.",
                        usedSubscriptionMetadataVersion,
                        leaderSupportedVersion,
                        leaderSupportedVersion);
                    usedSubscriptionMetadataVersion = leaderSupportedVersion;
                }
                processVersionThreeAssignment(info, partitions, activeTasks, topicToPartitionInfo);
                partitionsByHost = info.partitionsByHost();
                break;
            case VERSION_FOUR:
                if (leaderSupportedVersion > usedSubscriptionMetadataVersion) {
                    log.info("Sent a version {} subscription and group leader's latest supported version is {}. " +
                        "Upgrading subscription metadata version to {} for next rebalance.",
                        usedSubscriptionMetadataVersion,
                        leaderSupportedVersion,
                        leaderSupportedVersion);
                    usedSubscriptionMetadataVersion = leaderSupportedVersion;
                }
                processVersionFourAssignment(info, partitions, activeTasks, topicToPartitionInfo);
                partitionsByHost = info.partitionsByHost();
                break;
            default:
                throw new IllegalStateException("This code should never be reached. Please file a bug report at https://issues.apache.org/jira/projects/KAFKA/");
        }

        taskManager.setClusterMetadata(Cluster.empty().withPartitions(topicToPartitionInfo));
        taskManager.setPartitionsByHostState(partitionsByHost);
        taskManager.setAssignmentMetadata(activeTasks, info.standbyTasks());
        taskManager.updateSubscriptionsFromAssignment(partitions);
    }
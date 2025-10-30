    public void ensurePartitionAssignment() {
        if (!subscriptions.partitionAssignmentNeeded())
            return;

        SubscriptionState.RebalanceListener listener = subscriptions.listener();

        // execute the user's listener before rebalance
        log.debug("Revoking previously assigned partitions {}", this.subscriptions.assignedPartitions());
        try {
            Set<TopicPartition> revoked = new HashSet<>(subscriptions.assignedPartitions());
            listener.onPartitionsRevoked(revoked);
        } catch (Exception e) {
            log.error("User provided listener " + listener.underlying().getClass().getName()
                    + " failed on partition revocation: ", e);
        }

        reassignPartitions();

        // execute the user's listener after rebalance
        log.debug("Setting newly assigned partitions {}", this.subscriptions.assignedPartitions());
        try {
            Set<TopicPartition> assigned = new HashSet<>(subscriptions.assignedPartitions());
            listener.onPartitionsAssigned(assigned);
        } catch (Exception e) {
            log.error("User provided listener " + listener.underlying().getClass().getName()
                    + " failed on partition assignment: ", e);
        }
    }
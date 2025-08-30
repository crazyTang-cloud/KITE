    public boolean assignFromSubscribed(Collection<TopicPartition> assignments) {
        if (!this.partitionsAutoAssigned())
            throw new IllegalArgumentException("Attempt to dynamically assign partitions while manual assignment in use");

        Predicate<TopicPartition> predicate = topicPartition -> {
            if (this.subscribedPattern != null) {
                boolean match = this.subscribedPattern.matcher(topicPartition.topic()).matches();
                if (!match) {
                    log.info("Assigned partition {} for non-subscribed topic regex pattern; subscription pattern is {}",
                            topicPartition,
                            this.subscribedPattern);
                }
                return match;
            } else {
                boolean match = this.subscription.contains(topicPartition.topic());
                if (!match) {
                    log.info("Assigned partition {} for non-subscribed topic; subscription is {}", topicPartition, this.subscription);
                }
                return match;
            }
        };

        boolean assignmentMatchedSubscription = assignments.stream().allMatch(predicate);

        if (assignmentMatchedSubscription) {
            Map<TopicPartition, TopicPartitionState> assignedPartitionStates = partitionToStateMap(
                    assignments);
            fireOnAssignment(assignedPartitionStates.keySet());

            this.assignment.set(assignedPartitionStates);
        }

        return assignmentMatchedSubscription;
    }
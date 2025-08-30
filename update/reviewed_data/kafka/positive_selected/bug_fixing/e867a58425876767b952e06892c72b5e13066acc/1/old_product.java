    public synchronized boolean assignFromSubscribed(Collection<TopicPartition> assignments) {
        if (!this.partitionsAutoAssigned())
            throw new IllegalArgumentException("Attempt to dynamically assign partitions while manual assignment in use");

        boolean assignmentMatchedSubscription = true;
        for (TopicPartition topicPartition : assignments) {
            if (this.subscribedPattern != null) {
                assignmentMatchedSubscription = this.subscribedPattern.matcher(topicPartition.topic()).matches();
                if (!assignmentMatchedSubscription) {
                    log.info("Assigned partition {} for non-subscribed topic regex pattern; subscription pattern is {}",
                            topicPartition,
                            this.subscribedPattern);
                    break;
                }
            } else {
                assignmentMatchedSubscription = this.subscription.contains(topicPartition.topic());
                if (!assignmentMatchedSubscription) {
                    log.info("Assigned partition {} for non-subscribed topic; subscription is {}", topicPartition, this.subscription);
                    break;
                }
            }
        }

        if (assignmentMatchedSubscription) {
            Map<TopicPartition, TopicPartitionState> assignedPartitionStates = partitionToStateMap(
                    assignments);
            assignmentId++;
            this.assignment.set(assignedPartitionStates);
        }

        return assignmentMatchedSubscription;
    }
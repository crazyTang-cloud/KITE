    public void assignFromUser(Set<TopicPartition> partitions) {
        setSubscriptionType(SubscriptionType.USER_ASSIGNED);

        if (!this.assignment.keySet().equals(partitions)) {
            this.userAssignment = partitions;

            for (TopicPartition partition : partitions)
                if (!assignment.containsKey(partition))
                    addAssignedPartition(partition);
            this.assignment.keySet().retainAll(this.userAssignment);
            this.needsFetchCommittedOffsets = true;
        }
    }
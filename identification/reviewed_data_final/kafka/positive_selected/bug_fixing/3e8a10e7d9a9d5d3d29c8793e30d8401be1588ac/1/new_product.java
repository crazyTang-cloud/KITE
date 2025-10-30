    public Subscription subscription(Set<String> topics) {
        if (memberAssignment == null)
            return new Subscription(new ArrayList<>(topics));

        return new Subscription(new ArrayList<>(topics),
                serializeTopicPartitionAssignment(new ConsumerUserData(memberAssignment, Optional.of(generation))));
    }
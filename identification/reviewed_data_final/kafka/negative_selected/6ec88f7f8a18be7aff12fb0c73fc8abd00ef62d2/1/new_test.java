    public void testNormalJoinGroup() {
        subscriptions.subscribe(Arrays.asList(topicName), subscriptionListener);
        subscriptions.needReassignment();

        client.prepareResponse(consumerMetadataResponse(node, Errors.NONE.code()));
        coordinator.ensureCoordinatorKnown();

        // normal join group
        client.prepareResponse(joinGroupResponse(1, "consumer", Collections.singletonList(tp), Errors.NONE.code()));
        coordinator.ensurePartitionAssignment();

        assertFalse(subscriptions.partitionAssignmentNeeded());
        assertEquals(Collections.singleton(tp), subscriptions.assignedPartitions());
        assertEquals(1, subscriptionListener.revokedCount);
        assertEquals(Collections.emptySet(), subscriptionListener.revoked);
        assertEquals(1, subscriptionListener.assignedCount);
        assertEquals(Collections.singleton(tp), subscriptionListener.assigned);
    }
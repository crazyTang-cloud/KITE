    public void testNormalJoinGroup() {
        client.prepareResponse(consumerMetadataResponse(node, Errors.NONE.code()));

        // normal join group
        client.prepareResponse(joinGroupResponse(1, "consumer", Collections.singletonList(tp), Errors.NONE.code()));
        assertEquals(Collections.singletonList(tp),
            coordinator.assignPartitions(Collections.singletonList(topicName), time.milliseconds()));
        assertEquals(0, client.inFlightRequestCount());
    }
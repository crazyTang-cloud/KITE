    public void testCommitOffsetError() {
        client.prepareResponse(consumerMetadataResponse(node, Errors.NONE.code()));

        // async commit with coordinator not available
        client.prepareResponse(offsetCommitResponse(Collections.singletonMap(tp, Errors.CONSUMER_COORDINATOR_NOT_AVAILABLE.code())));
        coordinator.commitOffsets(Collections.singletonMap(tp, 100L), false, time.milliseconds());
        assertEquals(1, client.poll(0, time.milliseconds()).size());
        assertTrue(coordinator.coordinatorUnknown());
        // resume
        client.prepareResponse(consumerMetadataResponse(node, Errors.NONE.code()));

        // async commit with not coordinator
        client.prepareResponse(offsetCommitResponse(Collections.singletonMap(tp, Errors.NOT_COORDINATOR_FOR_CONSUMER.code())));
        coordinator.commitOffsets(Collections.singletonMap(tp, 100L), false, time.milliseconds());
        assertEquals(1, client.poll(0, time.milliseconds()).size());
        assertTrue(coordinator.coordinatorUnknown());
        // resume
        client.prepareResponse(consumerMetadataResponse(node, Errors.NONE.code()));

        // sync commit with not_coordinator
        client.prepareResponse(offsetCommitResponse(Collections.singletonMap(tp, Errors.NOT_COORDINATOR_FOR_CONSUMER.code())));
        client.prepareResponse(consumerMetadataResponse(node, Errors.NONE.code()));
        client.prepareResponse(offsetCommitResponse(Collections.singletonMap(tp, Errors.NONE.code())));
        coordinator.commitOffsets(Collections.singletonMap(tp, 100L), true, time.milliseconds());

        // sync commit with coordinator disconnected
        client.prepareResponse(offsetCommitResponse(Collections.singletonMap(tp, Errors.NONE.code())), true);
        client.prepareResponse(consumerMetadataResponse(node, Errors.NONE.code()));
        client.prepareResponse(offsetCommitResponse(Collections.singletonMap(tp, Errors.NONE.code())));
        coordinator.commitOffsets(Collections.singletonMap(tp, 100L), true, time.milliseconds());
    }
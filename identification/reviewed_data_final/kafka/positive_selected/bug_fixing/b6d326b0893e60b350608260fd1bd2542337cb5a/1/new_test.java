    public void testCommitOffsetError() {
        client.prepareResponse(consumerMetadataResponse(node, Errors.NONE.code()));
        coordinator.discoverConsumerCoordinator();
        client.poll(0, time.milliseconds());

        // async commit with coordinator not available
        client.prepareResponse(offsetCommitResponse(Collections.singletonMap(tp, Errors.CONSUMER_COORDINATOR_NOT_AVAILABLE.code())));
        coordinator.commitOffsets(Collections.singletonMap(tp, 100L), time.milliseconds());
        assertEquals(1, client.poll(0, time.milliseconds()).size());
        assertTrue(coordinator.coordinatorUnknown());
        // resume
        client.prepareResponse(consumerMetadataResponse(node, Errors.NONE.code()));
        coordinator.discoverConsumerCoordinator();
        client.poll(0, time.milliseconds());

        // async commit with not coordinator
        client.prepareResponse(offsetCommitResponse(Collections.singletonMap(tp, Errors.NOT_COORDINATOR_FOR_CONSUMER.code())));
        coordinator.commitOffsets(Collections.singletonMap(tp, 100L), time.milliseconds());
        assertEquals(1, client.poll(0, time.milliseconds()).size());
        assertTrue(coordinator.coordinatorUnknown());
        // resume
        client.prepareResponse(consumerMetadataResponse(node, Errors.NONE.code()));
        coordinator.discoverConsumerCoordinator();
        client.poll(0, time.milliseconds());

        // sync commit with not_coordinator
        client.prepareResponse(offsetCommitResponse(Collections.singletonMap(tp, Errors.NOT_COORDINATOR_FOR_CONSUMER.code())));
        client.prepareResponse(consumerMetadataResponse(node, Errors.NONE.code()));
        client.prepareResponse(offsetCommitResponse(Collections.singletonMap(tp, Errors.NONE.code())));
        RequestFuture<Void> result = coordinator.commitOffsets(Collections.singletonMap(tp, 100L), time.milliseconds());
        assertEquals(1, client.poll(0, time.milliseconds()).size());
        assertTrue(result.isDone());
        assertEquals(RequestFuture.RetryAction.FIND_COORDINATOR, result.retryAction());

        // sync commit with coordinator disconnected
        client.prepareResponse(offsetCommitResponse(Collections.singletonMap(tp, Errors.NONE.code())), true);
        client.prepareResponse(offsetCommitResponse(Collections.singletonMap(tp, Errors.NONE.code())));
        result = coordinator.commitOffsets(Collections.singletonMap(tp, 100L), time.milliseconds());

        assertEquals(0, client.poll(0, time.milliseconds()).size());
        assertTrue(result.isDone());
        assertEquals(RequestFuture.RetryAction.FIND_COORDINATOR, result.retryAction());

        client.prepareResponse(consumerMetadataResponse(node, Errors.NONE.code()));
        coordinator.discoverConsumerCoordinator();
        client.poll(0, time.milliseconds());

        result = coordinator.commitOffsets(Collections.singletonMap(tp, 100L), time.milliseconds());
        assertEquals(1, client.poll(0, time.milliseconds()).size());
        assertTrue(result.isDone());
        assertTrue(result.succeeded());
    }
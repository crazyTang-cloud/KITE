    public void testFetchDuringRebalance() {
        subscriptions.subscribe(Arrays.asList(topicName), listener);
        subscriptions.assignFromSubscribed(Arrays.asList(tp));
        subscriptions.seek(tp, 0);

        fetcher.sendFetches(cluster);

        // Now the rebalance happens and fetch positions are cleared
        subscriptions.assignFromSubscribed(Arrays.asList(tp));
        client.prepareResponse(fetchResponse(this.records.buffer(), Errors.NONE.code(), 100L, 0));
        consumerClient.poll(0);

        // The active fetch should be ignored since its position is no longer valid
        assertTrue(fetcher.fetchedRecords().isEmpty());
    }
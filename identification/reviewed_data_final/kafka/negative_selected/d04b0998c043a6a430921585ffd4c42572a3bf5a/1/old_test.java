    public void testFetchNormal() {
        subscriptions.assignFromUser(singleton(tp));
        subscriptions.seek(tp, 0);

        // normal fetch
        fetcher.sendFetches();
        assertTrue(fetcher.hasInFlightFetches());
        assertFalse(fetcher.hasCompletedFetches());

        client.prepareResponse(fetchResponse(this.records.buffer(), Errors.NONE.code(), 100L, 0));
        consumerClient.poll(0);
        assertTrue(fetcher.hasCompletedFetches());
        assertFalse(fetcher.hasInFlightFetches());

        Map<TopicPartition, List<ConsumerRecord<byte[], byte[]>>> partitionRecords = fetcher.fetchedRecords();
        assertTrue(partitionRecords.containsKey(tp));

        List<ConsumerRecord<byte[], byte[]>> records = partitionRecords.get(tp);
        assertEquals(3, records.size());
        assertEquals(4L, subscriptions.position(tp).longValue()); // this is the next fetching position
        long offset = 1;
        for (ConsumerRecord<byte[], byte[]> record : records) {
            assertEquals(offset, record.offset());
            offset += 1;
        }
    }
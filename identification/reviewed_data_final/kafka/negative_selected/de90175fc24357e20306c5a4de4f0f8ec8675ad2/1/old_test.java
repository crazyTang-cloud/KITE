    public void testConstructor() {
        Map<TopicPartition, CommittedOffset> expectedOffsets = new HashMap<>();
        expectedOffsets.put(new TopicPartition(topicOne, partitionOne),
                            new CommittedOffset(
                                offset,
                                metadata,
                                Optional.of((int) leaderEpoch)));
        expectedOffsets.put(new TopicPartition(topicTwo, partitionTwo),
                            new CommittedOffset(
                                offset,
                                metadata,
                                Optional.of((int) leaderEpoch)));

        TxnOffsetCommitRequest.Builder builder = new TxnOffsetCommitRequest.Builder(data);
        Map<TopicPartition, Errors> errorsMap = new HashMap<>();
        errorsMap.put(new TopicPartition(topicOne, partitionOne), Errors.NOT_COORDINATOR);
        errorsMap.put(new TopicPartition(topicTwo, partitionTwo), Errors.NOT_COORDINATOR);

        for (short version = 0; version <= ApiKeys.TXN_OFFSET_COMMIT.latestVersion(); version++) {
            TxnOffsetCommitRequest request = builder.build(version);
            assertEquals(expectedOffsets, request.offsets());
            assertEquals(data.topics(), TxnOffsetCommitRequest.getTopics(request.offsets()));

            TxnOffsetCommitResponse response =
                request.getErrorResponse(throttleTimeMs, Errors.NOT_COORDINATOR.exception());

            assertEquals(errorsMap, response.errors());
            assertEquals(Collections.singletonMap(Errors.NOT_COORDINATOR, 2), response.errorCounts());
            assertEquals(throttleTimeMs, response.throttleTimeMs());
        }
    }
    public RequestFuture<Void> commitOffsets(final Map<TopicPartition, Long> offsets, long now) {
        final RequestFuture<Void> future = newCoordinatorRequestFuture(now);
        if (future.isDone()) return future;

        if (offsets.isEmpty()) {
            future.complete(null);
        } else {
            // create the offset commit request
            Map<TopicPartition, OffsetCommitRequest.PartitionData> offsetData;
            offsetData = new HashMap<TopicPartition, OffsetCommitRequest.PartitionData>(offsets.size());
            for (Map.Entry<TopicPartition, Long> entry : offsets.entrySet())
                offsetData.put(entry.getKey(), new OffsetCommitRequest.PartitionData(entry.getValue(), ""));
            OffsetCommitRequest req = new OffsetCommitRequest(this.groupId,
                this.generation,
                this.consumerId,
                OffsetCommitRequest.DEFAULT_RETENTION_TIME,
                offsetData);

            RequestCompletionHandler handler = new CommitOffsetCompletionHandler(offsets, future);
            sendCoordinator(ApiKeys.OFFSET_COMMIT, req.toStruct(), handler, now);
        }

        return future;
    }
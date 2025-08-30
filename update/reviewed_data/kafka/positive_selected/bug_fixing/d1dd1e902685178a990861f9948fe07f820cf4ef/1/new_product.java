    public void commitOffsetsSync(Map<TopicPartition, OffsetAndMetadata> offsets) {
        while (true) {
            ensureCoordinatorKnown();
            ensurePartitionAssignment();

            RequestFuture<Void> future = sendOffsetCommitRequest(offsets);
            client.poll(future);

            if (future.succeeded()) {
                return;
            }

            if (!future.isRetriable()) {
                throw future.exception();
            }

            Utils.sleep(retryBackoffMs);
        }
    }
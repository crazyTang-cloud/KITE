    public void commitOffsets(final Map<TopicPartition, Long> offsets, boolean blocking, long now) {
        if (!offsets.isEmpty()) {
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

            // send request and possibly wait for response if it is blocking
            RequestCompletionHandler handler = new CommitOffsetCompletionHandler(offsets);

            if (blocking) {
                boolean done;
                do {
                    ClientResponse response = blockingCoordinatorRequest(ApiKeys.OFFSET_COMMIT, req.toStruct(), handler, now);

                    // check for errors
                    done = true;
                    OffsetCommitResponse commitResponse = new OffsetCommitResponse(response.responseBody());
                    for (short errorCode : commitResponse.responseData().values()) {
                        if (errorCode != Errors.NONE.code())
                            done = false;
                    }
                    if (!done) {
                        log.debug("Error in offset commit, backing off for {} ms before retrying again.",
                            this.retryBackoffMs);
                        Utils.sleep(this.retryBackoffMs);
                    }
                } while (!done);
            } else {
                this.client.send(initiateCoordinatorRequest(ApiKeys.OFFSET_COMMIT, req.toStruct(), handler, now));
            }
        }
    }
    public List<TopicPartition> assignPartitions(List<String> subscribedTopics, long now) {

        // send a join group request to the coordinator
        log.debug("(Re-)joining group {} with subscribed topics {}", groupId, subscribedTopics);

        // repeat processing the response until succeed or fatal error
        do {
            JoinGroupRequest request = new JoinGroupRequest(groupId,
                (int) this.sessionTimeoutMs,
                subscribedTopics,
                this.consumerId,
                this.assignmentStrategy);

            ClientResponse resp = this.blockingCoordinatorRequest(ApiKeys.JOIN_GROUP, request.toStruct(), null, now);
            JoinGroupResponse response = new JoinGroupResponse(resp.responseBody());
            short errorCode = response.errorCode();

            if (errorCode == Errors.NONE.code()) {
                this.consumerId = response.consumerId();
                this.generation = response.generationId();

                // set the flag to refresh last committed offsets
                this.subscriptions.needRefreshCommits();

                log.debug("Joined group: {}", response);

                // record re-assignment time
                this.sensors.partitionReassignments.record(time.milliseconds() - now);

                // return assigned partitions
                return response.assignedPartitions();
            } else if (errorCode == Errors.UNKNOWN_CONSUMER_ID.code()) {
                // reset the consumer id and retry immediately
                this.consumerId = JoinGroupRequest.UNKNOWN_CONSUMER_ID;
                log.info("Attempt to join group {} failed due to unknown consumer id, resetting and retrying.",
                    groupId);
            } else if (errorCode == Errors.CONSUMER_COORDINATOR_NOT_AVAILABLE.code()
                    || errorCode == Errors.NOT_COORDINATOR_FOR_CONSUMER.code()) {
                // re-discover the coordinator and retry with backoff
                coordinatorDead();
                Utils.sleep(this.retryBackoffMs);

                log.info("Attempt to join group {} failed due to obsolete coordinator information, retrying.",
                    groupId);
            } else if (errorCode == Errors.UNKNOWN_PARTITION_ASSIGNMENT_STRATEGY.code()
                    || errorCode == Errors.INCONSISTENT_PARTITION_ASSIGNMENT_STRATEGY.code()
                    || errorCode == Errors.INVALID_SESSION_TIMEOUT.code()) {
                // log the error and re-throw the exception
                log.error("Attempt to join group {} failed due to: {}",
                    groupId, Errors.forCode(errorCode).exception().getMessage());
                Errors.forCode(errorCode).maybeThrow();
            } else {
                // unexpected error, throw the exception
                throw new KafkaException("Unexpected error in join group response: "
                    + Errors.forCode(response.errorCode()).exception().getMessage());
            }
        } while (true);
    }
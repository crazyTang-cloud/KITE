    Mono<Void> markAsDeleted(MailQueueName mailQueueName, EnQueueId enQueueId) {
        return executor.executeVoid(insertOne.bind()
            .setString(QUEUE_NAME, mailQueueName.asString())
            .setUUID(ENQUEUE_ID, enQueueId.asUUID()));
    }
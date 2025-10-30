    Mono<Boolean> isDeleted(MailQueueName mailQueueName, EnQueueId enQueueId) {
        return executor.executeReturnExists(
            selectOne.bind()
                .setString(QUEUE_NAME, mailQueueName.asString())
                .setUUID(ENQUEUE_ID, enQueueId.asUUID()));
    }
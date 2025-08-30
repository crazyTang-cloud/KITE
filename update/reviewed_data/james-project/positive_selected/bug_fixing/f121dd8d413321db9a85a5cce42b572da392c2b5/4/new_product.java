    Mono<Void> updateBrowseStart(MailQueueName mailQueueName, Instant sliceStart) {
        return Mono.fromCompletionStage(executor.executeVoid(updateOne.bind()
            .setTimestamp(BROWSE_START, Date.from(sliceStart))
            .setString(QUEUE_NAME, mailQueueName.asString())));
    }
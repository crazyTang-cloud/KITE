    Mono<Void> markAsDeleted(MailQueueName mailQueueName, MailKey mailKey) {
        return Mono.fromCompletionStage(executor.executeVoid(insertOne.bind()
            .setString(QUEUE_NAME, mailQueueName.asString())
            .setString(MAIL_KEY, mailKey.getMailKey())));
    }
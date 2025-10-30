    CompletableFuture<Void> markAsDeleted(MailQueueName mailQueueName, MailKey mailKey) {
        return executor.executeVoid(insertOne.bind()
            .setString(QUEUE_NAME, mailQueueName.asString())
            .setString(MAIL_KEY, mailKey.getMailKey()));
    }
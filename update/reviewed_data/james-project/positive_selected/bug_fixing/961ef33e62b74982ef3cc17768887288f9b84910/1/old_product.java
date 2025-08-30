    Mono<Boolean> isDeleted(MailQueueName mailQueueName, MailKey mailKey) {
        return executor.executeReturnExists(
            selectOne.bind()
                .setString(QUEUE_NAME, mailQueueName.asString())
                .setString(MAIL_KEY, mailKey.getMailKey()));
    }
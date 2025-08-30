    Mono<Instant> findBrowseStart(MailQueueName queueName) {
        return selectOne(queueName)
            .map(this::getBrowseStart);
    }
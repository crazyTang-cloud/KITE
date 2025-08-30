    CompletableFuture<Optional<Instant>> findBrowseStart(MailQueueName queueName) {
        return selectOne(queueName)
            .thenApply(optional -> optional.map(this::getBrowseStart));
    }
    public CompletableFuture<Stream<SimpleMailbox>> retrieveAllMailboxes() {
        return executor.execute(listStatement.bind())
            .thenApply(cassandraUtils::convertToStream)
            .thenApply(stream -> stream.map(this::toMailboxWithId))
            .thenCompose(stream -> CompletableFutureUtil.allOf(stream.map(this::toMailboxWithAclFuture)));
    }
    public CompletableFuture<Optional<MessageUid>> retrieveFirstUnread(CassandraId cassandraId) {
        return cassandraAsyncExecutor.executeSingleRow(
            readStatement.bind()
                .setUUID(MAILBOX_ID, cassandraId.asUuid()))
            .thenApply(optional -> optional.map(row -> MessageUid.of(row.getLong(UID))));
    }
    public Mono<MessageUid> retrieveFirstUnread(CassandraId cassandraId) {
        return cassandraAsyncExecutor.executeSingleRowReactor(
            readStatement.bind()
                .setUUID(MAILBOX_ID, cassandraId.asUuid()))
            .map(row -> MessageUid.of(row.getLong(UID)));
    }
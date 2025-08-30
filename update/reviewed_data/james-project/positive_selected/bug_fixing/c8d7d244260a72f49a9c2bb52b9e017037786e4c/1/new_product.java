    public Mono<MailboxCounters> retrieveMailboxCounters(CassandraId mailboxId) {
        return cassandraAsyncExecutor.executeSingleRow(bindWithMailbox(mailboxId, readStatement))
            .map(row ->  MailboxCounters.builder()
                .count(row.getLong(CassandraMailboxCountersTable.COUNT))
                .unseen(row.getLong(CassandraMailboxCountersTable.UNSEEN))
                .build());
    }
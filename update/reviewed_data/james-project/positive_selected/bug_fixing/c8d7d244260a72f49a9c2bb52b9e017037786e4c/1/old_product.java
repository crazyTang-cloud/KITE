    public Mono<MailboxCounters> retrieveMailboxCounters(Mailbox mailbox) throws MailboxException {
        CassandraId mailboxId = (CassandraId) mailbox.getMailboxId();

        return cassandraAsyncExecutor.executeSingleRow(bindWithMailbox(mailboxId, readStatement))
            .map(row ->  MailboxCounters.builder()
                .count(row.getLong(CassandraMailboxCountersTable.COUNT))
                .unseen(row.getLong(CassandraMailboxCountersTable.UNSEEN))
                .build());
    }
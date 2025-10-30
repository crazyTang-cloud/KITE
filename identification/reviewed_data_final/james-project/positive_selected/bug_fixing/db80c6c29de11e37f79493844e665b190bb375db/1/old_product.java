    public Flux<ComposedMessageIdWithMetaData> retrieveMessages(CassandraId mailboxId, MessageRange set) {
        return retrieveRows(mailboxId, set)
            .map(this::fromRowToComposedMessageIdWithFlags);
    }
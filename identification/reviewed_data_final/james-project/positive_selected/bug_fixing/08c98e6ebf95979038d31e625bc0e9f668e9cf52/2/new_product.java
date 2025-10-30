    public Mono<Void> delete(MailboxSession session, Mailbox mailbox, Collection<MessageUid> expungedUids) {
        return elasticSearchIndexer
            .delete(expungedUids.stream()
                .map(uid ->  indexIdFor(mailbox, uid))
                .collect(Guavate.toImmutableList()),
                routingKeyFactory.from(mailbox.getMailboxId()))
            .then();
    }
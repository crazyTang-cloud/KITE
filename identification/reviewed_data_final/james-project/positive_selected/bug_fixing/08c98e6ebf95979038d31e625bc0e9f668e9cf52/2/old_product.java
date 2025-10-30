    public void delete(MailboxSession session, Mailbox mailbox, Collection<MessageUid> expungedUids) {
        elasticSearchIndexer
            .delete(expungedUids.stream()
                .map(uid ->  indexIdFor(mailbox, uid))
                .collect(Guavate.toImmutableList()),
                routingKeyFactory.from(mailbox.getMailboxId()))
            .block();
    }
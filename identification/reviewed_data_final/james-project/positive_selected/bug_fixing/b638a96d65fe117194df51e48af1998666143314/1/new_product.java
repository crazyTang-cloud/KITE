    public void delete(MailboxSession session, Mailbox mailbox, Collection<MessageUid> expungedUids) throws IOException {
            elasticSearchIndexer.delete(expungedUids.stream()
                .map(uid ->  indexIdFor(mailbox, uid))
                .collect(Guavate.toImmutableList()));
    }
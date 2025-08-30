    public void add(MailboxSession session, Mailbox mailbox, MailboxMessage message) throws IOException {
        LOGGER.info("Indexing mailbox {}-{} of user {} on message {}",
            mailbox.getName(),
            mailbox.getMailboxId(),
            session.getUser().asString(),
            message.getUid());

        String jsonContent = generateIndexedJson(mailbox, message, session);

        elasticSearchIndexer
            .index(indexIdFor(mailbox, message.getUid()), jsonContent, routingKeyFactory.from(mailbox.getMailboxId()))
            .block();
    }
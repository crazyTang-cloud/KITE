    public void deleteAll(MailboxSession session, Mailbox mailbox) {
            elasticSearchIndexer.deleteAllMatchingQuery(
                termQuery(
                    JsonMessageConstants.MAILBOX_ID,
                    mailbox.getMailboxId().serialize()));
    }
    public MailboxId rename(Mailbox mailbox) throws MailboxException {
        Preconditions.checkNotNull(mailbox.getMailboxId(), "A mailbox we want to rename should have a defined mailboxId");

        CassandraId cassandraId = (CassandraId) mailbox.getMailboxId();
        try {
            if (!tryRename(mailbox, cassandraId).block()) {
                throw new MailboxExistsException(mailbox.generateAssociatedPath().asString());
            }
        } catch (RuntimeException e) {
            if (e.getCause() instanceof MailboxNotFoundException) {
                throw (MailboxNotFoundException)e.getCause();
            }
            throw e;
        }
        return cassandraId;
    }
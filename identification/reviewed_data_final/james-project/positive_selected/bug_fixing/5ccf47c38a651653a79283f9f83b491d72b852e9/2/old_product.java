    public Mailbox create(MailboxPath mailboxPath, UidValidity uidValidity) throws MailboxException {
        CassandraId cassandraId = CassandraId.timeBased();
        Mailbox mailbox = new Mailbox(mailboxPath, uidValidity, cassandraId);

        if (!tryCreate(mailbox, cassandraId).block()) {
            throw new MailboxExistsException(mailbox.generateAssociatedPath().asString());
        }
        return mailbox;
    }
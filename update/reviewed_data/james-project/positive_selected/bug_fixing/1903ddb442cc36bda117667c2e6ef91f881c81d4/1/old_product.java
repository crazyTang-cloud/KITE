    public Mailbox findMailboxByPath(MailboxPath path) throws MailboxException {
        return mailboxPathV2DAO.retrieveId(path)
            .map(CassandraIdAndPath::getCassandraId)
            .flatMap(this::retrieveMailbox)
            .switchIfEmpty(fromPreviousTable(path))
            .blockOptional()
            .orElseThrow(() -> new MailboxNotFoundException(path));
    }
    public MessageManager getMailbox(MailboxId mailboxId, MailboxSession session)
            throws MailboxException {
        MailboxMapper mapper = mailboxSessionMapperFactory.getMailboxMapper(session);
        Mailbox mailboxRow = mapper.findMailboxById(mailboxId);

        if (mailboxRow == null) {
            LOGGER.info("Mailbox '" + mailboxId.serialize() + "' not found.");
            throw new MailboxNotFoundException(mailboxId.serialize());
        }
        
        if (! belongsToCurrentUser(mailboxRow, session)) {
            LOGGER.info("Mailbox '" + mailboxId.serialize() + "' does not belong to user '" + session.getUser() + "' but to '" + mailboxRow.getUser());
            throw new MailboxNotFoundException(mailboxId.serialize());
        }

        LOGGER.debug("Loaded mailbox " + mailboxId.serialize());

        return createMessageManager(mailboxRow, session);
    }
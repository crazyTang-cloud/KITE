    public MessageUid nextUid(Mailbox mailbox) throws MailboxException {
        return uidProvider.nextUid(mailboxSession, mailbox);
    }
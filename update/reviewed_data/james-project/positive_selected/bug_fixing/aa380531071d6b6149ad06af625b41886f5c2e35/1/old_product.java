    default boolean hasInbox(MailboxSession session) throws MailboxException {
        return mailboxExists(MailboxPath.inbox(session), session);
    }
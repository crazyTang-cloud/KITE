    default Publisher<Boolean> hasInbox(MailboxSession session) throws MailboxException {
        return mailboxExists(MailboxPath.inbox(session), session);
    }
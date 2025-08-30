    @VisibleForTesting void assertIsUserOwnerOfMailboxes(List<MailboxId> mailboxIds, MailboxSession session) throws MailboxNotOwnedException {
        if (containsMailboxNotOwn(mailboxIds, session)) {
            throw new MailboxNotOwnedException();
        }
    }
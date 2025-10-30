    @VisibleForTesting void assertIsUserOwnerOfMailboxes(CreationMessageEntry entry, MailboxSession session) throws MailboxNotOwnedException {
        if (containsMailboxNotOwn(entry.getValue().getMailboxIds(), session)) {
            throw new MailboxNotOwnedException();
        }
    }
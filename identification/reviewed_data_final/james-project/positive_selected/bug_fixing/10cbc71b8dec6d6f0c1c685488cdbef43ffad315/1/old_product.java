    @VisibleForTesting String getParentIdFromMailboxPath(MailboxPath mailboxPath, MailboxSession mailboxSession) throws MailboxException {
        List<MailboxPath> levels = mailboxPath.getHierarchyLevels(mailboxSession.getPathDelimiter());
        if (levels.size() <= 1) {
            return null;
        }
        MailboxPath parent = levels.get(levels.size() - 2);
        return getMailboxId(parent, mailboxSession);
    }
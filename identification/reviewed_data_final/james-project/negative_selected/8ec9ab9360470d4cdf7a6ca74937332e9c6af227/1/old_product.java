    public Optional<Mailbox> mailboxFromMailboxPath(MailboxPath mailboxPath, MailboxSession mailboxSession) {
        try {
            Optional<Role> role = Role.from(mailboxPath.getName());
            MessageManager mailbox = mailboxManager.getMailbox(mailboxPath, mailboxSession);
            MessageManager.MetaData mailboxMetaData = getMailboxMetaData(mailbox, mailboxSession);
            return Optional.ofNullable(Mailbox.builder()
                    .id(mailbox.getId().serialize())
                    .name(getName(mailboxPath, mailboxSession))
                    .parentId(getParentIdFromMailboxPath(mailboxPath, mailboxSession).map(MailboxId::serialize).orElse(null))
                    .role(role)
                    .unreadMessages(mailboxMetaData.getUnseenCount())
                    .totalMessages(mailboxMetaData.getMessageCount())
                    .sortOrder(SortOrder.getSortOrder(role))
                    .build());
        } catch (MailboxException e) {
            LOGGER.warn("Cannot find mailbox for :" + mailboxPath.getName(), e);
            return Optional.empty();
        }
    }
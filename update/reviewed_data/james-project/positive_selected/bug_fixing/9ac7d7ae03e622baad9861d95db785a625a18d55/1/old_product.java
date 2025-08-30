    public QuotaRoot getQuotaRoot(MailboxId mailboxId, MailboxSession mailboxSession) throws MailboxException {
        User user = User.fromUsername(
            factory.getMailboxMapper(mailboxSession)
                .findMailboxById(mailboxId)
                .generateAssociatedPath()
                .getUser());

        return forUser(user);
    }
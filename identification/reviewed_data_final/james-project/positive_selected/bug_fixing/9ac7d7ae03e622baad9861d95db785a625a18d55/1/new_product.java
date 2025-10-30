    public QuotaRoot getQuotaRoot(MailboxId mailboxId) throws MailboxException {
        MailboxSession session = mailboxManager.createSystemSession("DefaultUserQuotaRootResolver");
        User user = User.fromUsername(
            factory.getMailboxMapper(session)
                .findMailboxById(mailboxId)
                .generateAssociatedPath()
                .getUser());

        return forUser(user);
    }
    public List<Mailbox> retrieveAssociatedMailboxes(QuotaRoot quotaRoot, MailboxSession mailboxSession) throws MailboxException {
        List<String> parts = QUOTA_ROOT_DESERIALIZER.toParts(quotaRoot.getValue());
        String namespace = parts.get(0);
        String user = parts.get(1);
        return factory.getMailboxMapper(mailboxSession)
            .findMailboxWithPathLike(new MailboxPath(namespace, user, "%"));
    }
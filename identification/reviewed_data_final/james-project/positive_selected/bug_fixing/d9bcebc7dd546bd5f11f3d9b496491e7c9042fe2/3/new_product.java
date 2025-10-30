    public void deleteRegistryFor(MailboxId mailboxId) {
        listeners.removeAll(mailboxId);
    }
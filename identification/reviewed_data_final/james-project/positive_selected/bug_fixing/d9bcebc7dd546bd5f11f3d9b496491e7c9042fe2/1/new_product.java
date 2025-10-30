    public List<MailboxListener> getLocalMailboxListeners(MailboxId mailboxId) {
        return ImmutableList.copyOf(listeners.get(mailboxId));
    }
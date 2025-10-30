    public List<MailboxListener> getLocalMailboxListeners(MailboxPath path) {
        return ImmutableList.copyOf(listeners.get(path));
    }
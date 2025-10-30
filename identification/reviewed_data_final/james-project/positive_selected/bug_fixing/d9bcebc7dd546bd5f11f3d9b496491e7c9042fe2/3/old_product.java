    public void deleteRegistryFor(MailboxPath path) {
        listeners.removeAll(path);
    }
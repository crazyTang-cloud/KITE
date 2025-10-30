    synchronized void addListener(RegistrationKey registrationKey, MailboxListener listener, Runnable runIfEmpty) {
        if (listeners.get(registrationKey).isEmpty()) {
            runIfEmpty.run();
        }
        listeners.put(registrationKey, listener);
    }
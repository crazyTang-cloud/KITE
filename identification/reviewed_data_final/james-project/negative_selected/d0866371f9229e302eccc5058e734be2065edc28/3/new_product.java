    void addListener(RegistrationKey registrationKey, MailboxListener listener, Runnable runIfEmpty) {
        synchronized (listeners) {
            if (listeners.get(registrationKey).isEmpty()) {
                runIfEmpty.run();
            }
            listeners.put(registrationKey, listener);
        }
    }
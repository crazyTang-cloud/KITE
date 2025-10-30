    void removeListener(RegistrationKey registrationKey, MailboxListener listener, Runnable runIfEmpty) {
        synchronized (listeners) {
            boolean wasRemoved = listeners.remove(registrationKey, listener);
            if (wasRemoved && listeners.get(registrationKey).isEmpty()) {
                runIfEmpty.run();
            }
        }
    }
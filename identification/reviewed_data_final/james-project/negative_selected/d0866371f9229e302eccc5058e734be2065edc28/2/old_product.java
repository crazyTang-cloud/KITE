    synchronized void removeListener(RegistrationKey registrationKey, MailboxListener listener, Runnable runIfEmpty) {
        boolean wasRemoved = listeners.remove(registrationKey, listener);
        if (wasRemoved && listeners.get(registrationKey).isEmpty()) {
            runIfEmpty.run();
        }
    }
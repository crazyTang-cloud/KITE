    Flux<MailboxListener> getLocalMailboxListeners(RegistrationKey registrationKey) {
        return Flux.fromIterable(listeners.get(registrationKey));
    }
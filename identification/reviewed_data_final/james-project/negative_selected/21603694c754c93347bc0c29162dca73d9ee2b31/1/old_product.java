    public void start() {
        if (!isRunning.get()) {
            sender = RabbitFlux.createSender(new SenderOptions().connectionMono(connectionMono));
            mailboxListenerRegistry = new MailboxListenerRegistry();
            keyRegistrationHandler = new KeyRegistrationHandler(eventBusId, eventSerializer, sender, connectionMono, routingKeyConverter, mailboxListenerRegistry);
            groupRegistrationHandler = new GroupRegistrationHandler(eventSerializer, sender, connectionMono, retryBackoff, eventDeadLetters);
            eventDispatcher = new EventDispatcher(eventBusId, eventSerializer, sender, mailboxListenerRegistry);

            eventDispatcher.start();
            keyRegistrationHandler.start();
            isRunning.set(true);
        }
    }
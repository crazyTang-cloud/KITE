    public void event(Event event) {
        if (event instanceof MessageMoveEvent) {
            MessageMoveEvent messageMoveEvent = (MessageMoveEvent) event;
            if (isMessageMovedToSpamMailbox(messageMoveEvent)) {
                LOGGER.debug("Spam event detected");
                ImmutableList<InputStream> messages = retrieveMessages(messageMoveEvent);
                spamAssassin.learnSpam(messages, messageMoveEvent.getSession().getUser().getUserName());
            }
            if (isMessageMovedOutOfSpamMailbox(messageMoveEvent)) {
                ImmutableList<InputStream> messages = retrieveMessages(messageMoveEvent);
                spamAssassin.learnHam(messages, messageMoveEvent.getSession().getUser().getUserName());
            }
        }
        if (event instanceof EventFactory.AddedImpl) {
            EventFactory.AddedImpl addedEvent = (EventFactory.AddedImpl) event;
            if (addedEvent.getMailboxPath().isInbox()) {
                List<InputStream> contents = addedEvent.getAvailableMessages()
                    .values()
                    .stream()
                    .map(Throwing.function(MailboxMessage::getFullContent))
                    .collect(Guavate.toImmutableList());
                spamAssassin.learnHam(contents, addedEvent.getSession().getUser().getUserName());
            }
        }
    }
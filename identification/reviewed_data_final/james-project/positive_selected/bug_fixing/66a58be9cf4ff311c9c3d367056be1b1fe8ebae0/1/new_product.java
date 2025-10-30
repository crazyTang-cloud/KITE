    public void event(MailboxEvent event) {
        if (event instanceof FlagsUpdated) {
            for (UpdatedFlags updatedFlags : ((FlagsUpdated) event).getUpdatedFlags()) {
                impactingMessageEvents.put(updatedFlags.getUid(), new FlagsMessageEvent(mailboxPath, updatedFlags.getUid(), updatedFlags.getNewFlags()));
            }
        } else if (event instanceof Expunged) {
            for (MessageUid uid: ((Expunged) event).getUids()) {
                impactingMessageEvents.put(uid, new MessageDeletedEvent(mailboxPath, uid));
            }
        }
    }
    public void removeListenerShouldWork() {
        testee.addListener(MAILBOX_ID, mailboxListener);

        testee.removeListener(MAILBOX_ID, mailboxListener);

        assertThat(testee.getLocalMailboxListeners(MAILBOX_ID)).isEmpty();
    }
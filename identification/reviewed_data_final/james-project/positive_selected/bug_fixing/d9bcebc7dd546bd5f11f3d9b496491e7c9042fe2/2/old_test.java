    public void removeListenerShouldWork() throws Exception {
        testee.addListener(MAILBOX_PATH, mailboxListener);

        testee.removeListener(MAILBOX_PATH, mailboxListener);

        assertThat(testee.getLocalMailboxListeners(MAILBOX_PATH)).isEmpty();
    }
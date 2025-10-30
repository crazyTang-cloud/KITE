    public void addListenerShouldAddAListenerOnCorrectPath() {
        testee.addListener(MAILBOX_ID, mailboxListener);

        assertThat(testee.getLocalMailboxListeners(OTHER_MAILBOX_ID)).isEmpty();
    }
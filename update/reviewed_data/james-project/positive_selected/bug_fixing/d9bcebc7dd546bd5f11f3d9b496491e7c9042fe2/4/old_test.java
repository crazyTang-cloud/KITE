    public void addListenerShouldAddAListenerOnCorrectPath() throws Exception {
        testee.addListener(MAILBOX_PATH, mailboxListener);

        assertThat(testee.getLocalMailboxListeners(OTHER_MAILBOX_PATH)).isEmpty();
    }
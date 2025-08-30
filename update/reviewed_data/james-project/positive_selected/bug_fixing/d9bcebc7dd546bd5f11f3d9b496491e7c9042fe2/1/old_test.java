    public void getLocalMailboxListenersShouldReturnEmptyList() {
        assertThat(testee.getLocalMailboxListeners(MAILBOX_PATH)).isEmpty();
    }
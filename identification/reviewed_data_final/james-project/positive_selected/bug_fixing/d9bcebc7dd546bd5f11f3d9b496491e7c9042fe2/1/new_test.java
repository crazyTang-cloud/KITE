    public void getLocalMailboxListenersShouldReturnEmptyList() {
        assertThat(testee.getLocalMailboxListeners(MAILBOX_ID)).isEmpty();
    }
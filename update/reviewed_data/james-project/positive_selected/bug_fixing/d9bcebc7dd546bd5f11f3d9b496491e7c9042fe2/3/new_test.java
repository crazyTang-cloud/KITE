    public void deleteRegistryForShouldRemoveAllListeners() {
        testee.addListener(MAILBOX_ID, mailboxListener);
        testee.addListener(MAILBOX_ID, otherMailboxListener);

        testee.deleteRegistryFor(MAILBOX_ID);

        assertThat(testee.getLocalMailboxListeners(MAILBOX_ID)).isEmpty();
    }
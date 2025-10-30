    public void deleteRegistryForShouldRemoveAllListeners() throws Exception {
        testee.addListener(MAILBOX_PATH, mailboxListener);
        testee.addListener(MAILBOX_PATH, otherMailboxListener);

        testee.deleteRegistryFor(MAILBOX_PATH);

        assertThat(testee.getLocalMailboxListeners(MAILBOX_PATH)).isEmpty();
    }
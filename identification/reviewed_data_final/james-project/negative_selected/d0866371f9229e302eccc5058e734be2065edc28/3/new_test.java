    void addListenerShouldRunTaskWhenNoPreviouslyRegisteredListeners() {
        MailboxListener listener = event -> {};

        AtomicBoolean atomicBoolean = new AtomicBoolean(false);
        testee.addListener(KEY_1, listener, () -> atomicBoolean.set(true));

        assertThat(atomicBoolean).isTrue();
    }
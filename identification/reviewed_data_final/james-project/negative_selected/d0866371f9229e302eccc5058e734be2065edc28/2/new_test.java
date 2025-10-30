    void removeListenerShouldNotRunTaskWhenNoListener() {
        MailboxListener listener = event -> {};

        AtomicBoolean atomicBoolean = new AtomicBoolean(false);
        testee.removeListener(KEY_1, listener, () -> atomicBoolean.set(true));

        assertThat(atomicBoolean).isFalse();
    }
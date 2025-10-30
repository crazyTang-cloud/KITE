    public void createMailboxSessionShouldThrowWhenAuthHeaderIsEmpty() throws Exception {
        assertThatThrownBy(() -> testee.createMailboxSession(Stream.empty()))
            .isExactlyInstanceOf(NoValidAuthHeaderException.class);
    }
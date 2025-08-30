    public void processShouldThrowWhenOutboxNotFound() {
        // Given
        SetMessagesCreationProcessor<TestId> sut = new SetMessagesCreationProcessor<TestId>(null, null, null, null, null, null) {
            @Override
            protected Optional<Mailbox<TestId>> getOutbox(MailboxSession session) throws MailboxException {
                return Optional.empty();
            }
        };
        // When
        sut.process(buildFakeCreationRequest(), null);
    }
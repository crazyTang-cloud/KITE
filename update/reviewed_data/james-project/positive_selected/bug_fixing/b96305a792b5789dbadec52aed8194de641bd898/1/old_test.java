    void storeShouldThrowWhenMessageIdIsNotCassandraType() {
        assertThatThrownBy(() -> testee.store(TestMessageId.of(1), PREVIEW_1))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("MessageId type is required to be CassandraMessageId");
    }
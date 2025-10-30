    void buildMailShouldThrowWhenNullMailboxMessage() throws Exception {
        MessageFactory.MetaDataWithContent message = null;
        assertThatThrownBy(() -> MessageSender.buildMail(message, envelope)).isInstanceOf(NullPointerException.class);
    }
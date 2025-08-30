    void buildMailShouldThrowWhenNullMailboxMessage() throws Exception {
        MessageViewFactory.MetaDataWithContent message = null;
        assertThatThrownBy(() -> MessageSender.buildMail(message, envelope)).isInstanceOf(NullPointerException.class);
    }
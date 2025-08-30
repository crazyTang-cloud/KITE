    void buildMailShouldThrowWhenNullMailboxMessage() throws Exception {
        MessageFullViewFactory.MetaDataWithContent message = null;
        assertThatThrownBy(() -> MessageSender.buildMail(message, envelope)).isInstanceOf(NullPointerException.class);
    }
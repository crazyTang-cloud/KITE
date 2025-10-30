    public void getSerializedMessageIdIfSupportedByUnderlyingStorageOrNullForMessageIdThatSerializeReturnNullShouldReturnNull() {
        //given
        MessageId invalidMessageIdThatReturnNull = mock(MessageId.class);
        when(invalidMessageIdThatReturnNull.serialize())
            .thenReturn(null);

        MailboxMessage message = mock(MailboxMessage.class);
        when(message.getMessageId())
            .thenReturn(invalidMessageIdThatReturnNull);

        //when
        String serialiazedMessageId = SearchUtil.getSerializedMessageIdIfSupportedByUnderlyingStorageOrNull(message);

        //expect
        assertNull(serialiazedMessageId);
    }
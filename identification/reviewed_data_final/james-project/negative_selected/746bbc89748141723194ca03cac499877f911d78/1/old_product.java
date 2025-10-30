    public static String getSerializedMessageIdIfSupportedByUnderlyingStorageOrNull(MailboxMessage mailboxMessage) {
        try {
            MessageId messageId = mailboxMessage.getMessageId();
            if (messageId != null) {
                return messageId.serialize();
            }
        } catch(UnsupportedOperationException e) {}

        return null;
    }
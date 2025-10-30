    DeletedMessage convert(DeletedMessageMetadata deletedMessageMetadata, MailboxMessage mailboxMessage) throws IOException {
        Preconditions.checkNotNull(deletedMessageMetadata);
        Preconditions.checkNotNull(mailboxMessage);

        Optional<Message> mimeMessage = parseMessage(mailboxMessage);

        return DeletedMessage.builder()
            .messageId(deletedMessageMetadata.getMessageId())
            .originMailboxes(deletedMessageMetadata.getOwnerMailboxes())
            .user(retrieveOwner(deletedMessageMetadata))
            .deliveryDate(retrieveDeliveryDate(mimeMessage, mailboxMessage))
            .deletionDate(ZonedDateTime.ofInstant(clock.instant(), ZoneOffset.UTC))
            .sender(retrieveSender(mimeMessage))
            .recipients(retrieveRecipients(mimeMessage))
            .hasAttachment(mailboxMessage.getAttachments().iterator().hasNext())
            .subject(mimeMessage.map(Message::getSubject))
            .build();
    }
    public MessageMetadataView fromMessageResults(Collection<MessageResult> messageResults) throws MailboxException {
        assertOneMessageId(messageResults);

        MessageResult firstMessageResult = messageResults.iterator().next();
        List<MailboxId> mailboxIds = getMailboxIds(messageResults);

        return MessageMetadataView.messageMetadataBuilder()
            .id(firstMessageResult.getMessageId())
            .mailboxIds(mailboxIds)
            .blobId(BlobId.of(blobManager.toBlobId(firstMessageResult.getMessageId())))
            .threadId(firstMessageResult.getMessageId().serialize())
            .keywords(getKeywords(messageResults))
            .size(firstMessageResult.getSize())
            .build();
    }
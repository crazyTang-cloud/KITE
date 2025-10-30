    public MessageFullView fromMetaDataWithContent(MetaDataWithContent message) throws MailboxException {
        Message mimeMessage = parse(message);
        MessageContent messageContent = extractContent(mimeMessage);
        Optional<String> htmlBody = messageContent.getHtmlBody();
        Optional<String> mainTextContent = mainTextContent(messageContent);
        Optional<String> textBody = computeTextBodyIfNeeded(messageContent, mainTextContent);

        Optional<Preview> preview = mainTextContent.map(Preview::compute);

        return MessageFullView.builder()
                .id(message.getMessageId())
                .blobId(BlobId.of(blobManager.toBlobId(message.getMessageId())))
                .threadId(message.getMessageId().serialize())
                .mailboxIds(message.getMailboxIds())
                .inReplyToMessageId(Helpers.getHeader(mimeMessage, "in-reply-to"))
                .keywords(message.getKeywords())
                .subject(Strings.nullToEmpty(mimeMessage.getSubject()).trim())
                .headers(Helpers.toMap(mimeMessage.getHeader().getFields()))
                .from(Helpers.firstFromMailboxList(mimeMessage.getFrom()))
                .to(Helpers.fromAddressList(mimeMessage.getTo()))
                .cc(Helpers.fromAddressList(mimeMessage.getCc()))
                .bcc(Helpers.fromAddressList(mimeMessage.getBcc()))
                .replyTo(Helpers.fromAddressList(mimeMessage.getReplyTo()))
                .size(message.getSize())
                .date(getDateFromHeaderOrInternalDateOtherwise(mimeMessage, message))
                .textBody(textBody)
                .htmlBody(htmlBody)
                .preview(preview)
                .attachments(getAttachments(message.getAttachments()))
                .build();
    }
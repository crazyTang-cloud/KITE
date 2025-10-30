    public Message fromMetaDataWithContent(MetaDataWithContent message) throws MailboxException {
        org.apache.james.mime4j.dom.Message mimeMessage = parse(message);
        MessageContent messageContent = extractContent(mimeMessage);
        Optional<String> htmlBody = messageContent.getHtmlBody();
        Optional<String> textBody = textBodyAndComputeFromHtmlBodyIfNeeded(htmlBody, messageContent.getTextBody());
        return Message.builder()
                .id(message.getMessageId())
                .blobId(BlobId.of(String.valueOf(message.getUid().asLong())))
                .threadId(message.getMessageId().serialize())
                .mailboxIds(message.getMailboxIds())
                .inReplyToMessageId(getHeader(mimeMessage, "in-reply-to"))
                .isUnread(! message.getFlags().contains(Flags.Flag.SEEN))
                .isFlagged(message.getFlags().contains(Flags.Flag.FLAGGED))
                .isAnswered(message.getFlags().contains(Flags.Flag.ANSWERED))
                .isDraft(message.getFlags().contains(Flags.Flag.DRAFT))
                .subject(Strings.nullToEmpty(mimeMessage.getSubject()).trim())
                .headers(toMap(mimeMessage.getHeader().getFields()))
                .from(firstFromMailboxList(mimeMessage.getFrom()))
                .to(fromAddressList(mimeMessage.getTo()))
                .cc(fromAddressList(mimeMessage.getCc()))
                .bcc(fromAddressList(mimeMessage.getBcc()))
                .replyTo(fromAddressList(mimeMessage.getReplyTo()))
                .size(message.getSize())
                .date(message.getInternalDateAsZonedDateTime())
                .textBody(textBody)
                .htmlBody(htmlBody)
                .preview(getPreview(messageContent, textBody))
                .attachments(getAttachments(message.getAttachments()))
                .build();
    }
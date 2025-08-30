    public static Message fromMailboxMessage(org.apache.james.mailbox.store.mail.model.Message<? extends MailboxId> mailboxMessage,
            Function<Long, MessageId> uidToMessageId) {
        IndexableMessage im = IndexableMessage.from(mailboxMessage, new DefaultTextExtractor(), UTC_ZONE_ID);
        if (im.getHasAttachment()) {
            throw new NotImplementedException();
        }
        return builder()
                .id(uidToMessageId.apply(im.getId()))
                .blobId(String.valueOf(im.getId()))
                .threadId(String.valueOf(im.getId()))
                .mailboxIds(ImmutableList.of(im.getMailboxId()))
                .inReplyToMessageId(getHeaderAsSingleValue(im, "in-reply-to"))
                .isUnread(im.isUnRead())
                .isFlagged(im.isFlagged())
                .isAnswered(im.isAnswered())
                .isDraft(im.isDraft())
                .subject(getSubject(im))
                .headers(toMap(im.getHeaders()))
                .from(firstElasticSearchEmailers(im.getFrom()))
                .to(fromElasticSearchEmailers(im.getTo()))
                .cc(fromElasticSearchEmailers(im.getCc()))
                .bcc(fromElasticSearchEmailers(im.getBcc()))
                .replyTo(fromElasticSearchEmailers(im.getReplyTo()))
                .size(im.getSize())
                .date(getInternalDate(mailboxMessage, im))
                .preview(getPreview(im))
                .textBody(im.getBodyText().map(Strings::emptyToNull).orElse(null))
                .build();
    }
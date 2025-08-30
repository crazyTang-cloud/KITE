    public void saveShouldStoreMessageWithAttachmentButNoCid() throws Exception {
        messageWith1Attachment = createMessage(messageId, CONTENT, BODY_START, new PropertyBuilder(),
                ImmutableList.of(MessageAttachment.builder()
                        .attachment(attachment)
                        .isInline(true)
                        .build()));

        testee.save(messageWith1Attachment).join();

        List<Optional<MessageAttachmentRepresentation>> attachmentRepresentation =
            testee.retrieveMessages(messageIds, MessageMapper.FetchType.Body, Limit.unlimited())
                .get()
                .map(pair -> pair.getRight())
                .map(streamAttachemnt -> streamAttachemnt.findFirst())
                .collect(Guavate.toImmutableList());

        assertThat(attachmentRepresentation).hasSize(1);
        assertThat(attachmentRepresentation.get(0).get().getCid().isPresent()).isFalse();
    }
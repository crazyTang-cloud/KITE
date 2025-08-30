    public void getAttachmentsShouldReturnEmptyByDefault() {
        AttachmentId attachmentId = AttachmentId.from("1");
        Set<AttachmentId> attachmentIds = ImmutableSet.of(attachmentId);

        Attachment attachment = Attachment.builder()
            .attachmentId(attachmentId)
            .bytes("attachment".getBytes())
            .type("type")
            .build();
        when(attachmentMapper.getAttachments(attachmentIds))
            .thenReturn(ImmutableList.of(attachment));

        Collection<MessageAttachment> attachments = testee.getAttachments(ImmutableList.of());

        assertThat(attachments).isEmpty();
    }
    void deleteAttachmentShouldRemoveAttachment() throws Exception {
        Attachment attachment = Attachment.builder()
            .attachmentId(ATTACHMENT_ID)
            .type("application/json")
            .bytes("{\"property\":`\"value\"}".getBytes(StandardCharsets.UTF_8))
            .build();
        testee.storeAttachment(attachment).join();

        testee.deleteAttachment(attachment.getAttachmentId()).block();

        assertThat(testee.getAttachment(attachment.getAttachmentId()).blockOptional())
            .isEmpty();
    }
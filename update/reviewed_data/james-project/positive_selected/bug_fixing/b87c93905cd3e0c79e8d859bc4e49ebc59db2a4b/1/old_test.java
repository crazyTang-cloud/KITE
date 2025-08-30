    public void buildShouldSetAttributesWhenAllAreGiven() {
        Attachment attachment = Attachment.builder()
                .bytes("content".getBytes())
                .type("type")
                .build();
        MessageAttachment expectedMessageAttachment = new MessageAttachment(attachment, Optional.of("name"), Optional.of("cid"), true);

        MessageAttachment messageAttachment = MessageAttachment.builder()
            .attachment(attachment)
            .name("name")
            .cid("cid")
            .isInline(true)
            .build();

        assertThat(messageAttachment).isEqualTo(expectedMessageAttachment);
    }
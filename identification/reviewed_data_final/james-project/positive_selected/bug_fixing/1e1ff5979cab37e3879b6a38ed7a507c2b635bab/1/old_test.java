    public void buildShouldThrowWhenPreviewIsNull() {
        Message.builder().id(TestMessageId.of(1)).blobId(BlobId.of("blobId")).threadId("threadId").fluentMailboxIds().headers(ImmutableMap.of())
            .subject("subject").size(123).date(ZonedDateTime.now()).build();
    }
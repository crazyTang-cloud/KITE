    public void flagsShouldBeSetIntoMessage() throws Exception {
        Flags flags = new Flags();
        flags.add(Flag.ANSWERED);
        flags.add(Flag.FLAGGED);
        flags.add(Flag.DRAFT);
        org.apache.james.mailbox.store.mail.model.Message<TestId> testMail = new SimpleMessage<>(
                INTERNAL_DATE,
                0,
                0,
                new SharedByteArrayInputStream("".getBytes()),
                flags,
                new PropertyBuilder(),
                MAILBOX_ID);
        testMail.setModSeq(MOD_SEQ);
        
        Message testee = Message.fromMailboxMessage(testMail, x -> MessageId.of("user-box-" + x));
        Message expected = Message.builder()
                .id(MessageId.of("user-box-0"))
                .blobId("0")
                .threadId("0")
                .mailboxIds(ImmutableList.of(MAILBOX_ID.serialize()))
                .isUnread(true)
                .isFlagged(true)
                .isAnswered(true)
                .isDraft(true)
                .headers(ImmutableMap.of())
                .subject("(No subject)")
                .size(0)
                .date(ZONED_DATE)
                .preview("(Empty)")
                .build();
        assertThat(testee).isEqualToComparingFieldByField(expected);
    }
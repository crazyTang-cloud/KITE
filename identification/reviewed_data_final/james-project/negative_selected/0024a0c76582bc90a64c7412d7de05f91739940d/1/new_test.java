    public void fromMetaDataWithContentShouldRemoveUnsupportedKeyword() throws Exception {
        Flags flags = FlagsBuilder.builder()
            .add(Flag.ANSWERED, Flag.DELETED, Flag.RECENT)
            .add(FORWARDED)
            .build();
        ImmutableMap<String, Boolean> keywords = Keywords.factory()
            .filterImapNonExposedKeywords()
            .fromFlags(flags)
            .asMap();

        MetaDataWithContent testMail = MetaDataWithContent.builder()
            .uid(MessageUid.of(2))
            .flags(flags)
            .size(0)
            .internalDate(INTERNAL_DATE)
            .content(new ByteArrayInputStream("".getBytes(Charsets.UTF_8)))
            .attachments(ImmutableList.of())
            .mailboxId(MAILBOX_ID)
            .messageId(TestMessageId.of(2))
            .build();
        Message testee = messageFactory.fromMetaDataWithContent(testMail);
        assertThat(testee.getKeywords()).containsAllEntriesOf(keywords);
    }
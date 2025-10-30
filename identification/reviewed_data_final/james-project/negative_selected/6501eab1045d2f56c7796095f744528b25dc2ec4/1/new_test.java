    public void IsWildShouldReturnTrueWhenOnlyLocalWildcard() throws Exception {
        //Given
        MailboxQuery testee = MailboxQuery.builder()
            .base(mailboxPath)
            .expression("%")
            .mailboxSession(mailboxSession)
            .build();
        //When
        boolean actual = testee.isWild();
        //Then
        assertThat(actual).isTrue();
    }
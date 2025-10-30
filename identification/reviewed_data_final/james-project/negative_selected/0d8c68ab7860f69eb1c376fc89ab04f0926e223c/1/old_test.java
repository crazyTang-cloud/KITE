    void matchShouldReturnEmptyWhenNoRecipient() throws Exception {
        Dlp dlp = new Dlp(MATCH_ALL_FOR_ALL_DOMAINS);

        FakeMail mail = FakeMail.builder().sender(RECIPIENT1).build();

        assertThat(dlp.match(mail)).isEmpty();
    }
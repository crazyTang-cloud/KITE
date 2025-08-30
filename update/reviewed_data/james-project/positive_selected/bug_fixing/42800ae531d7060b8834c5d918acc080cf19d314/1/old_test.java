    public void dispatchShouldUpdateReturnPath() throws Exception {
        MailDispatcher testee = MailDispatcher.builder()
            .log(mock(Log.class))
            .mailetContext(fakeMailContext)
            .mailStorer(mailStorer)
            .consume(false)
            .build();

        FakeMail mail = FakeMail.builder()
            .sender(MailAddressFixture.OTHER_AT_JAMES)
            .recipients(MailAddressFixture.ANY_AT_JAMES)
            .mimeMessage(new MimeMessage(Session.getDefaultInstance(new Properties())))
            .state("state")
            .build();
        testee.dispatch(mail);

        ArgumentCaptor<Mail> mailCaptor = ArgumentCaptor.forClass(Mail.class);
        verify(mailStorer).storeMail(any(MailAddress.class), any(MailAddress.class), mailCaptor.capture());

        assertThat(mailCaptor.getValue().getMessage().getHeader(RFC2822Headers.RETURN_PATH))
            .containsExactly("<" + MailAddressFixture.OTHER_AT_JAMES +">");
    }
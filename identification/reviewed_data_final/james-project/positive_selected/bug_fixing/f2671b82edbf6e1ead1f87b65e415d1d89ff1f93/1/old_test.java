    public void getReplyToShouldReturnNullWhenReplyToEqualsToUnaltered() throws Exception {
        ReplyToUtils testee = ReplyToUtils.from(SpecialAddress.UNALTERED);

        FakeMail fakeMail = FakeMail.defaultFakeMail();

        MailAddress replyTo = testee.getReplyTo(fakeMail);

        assertThat(replyTo).isNull();
    }
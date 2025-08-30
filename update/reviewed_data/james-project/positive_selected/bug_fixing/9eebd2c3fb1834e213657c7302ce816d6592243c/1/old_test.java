    public void getReplyToShouldReturnreplytoValueWhenSet() throws Exception {
        FakeMailetConfig mailetConfig = FakeMailetConfig.builder()
                .mailetName("mailet")
                .setProperty("replyto", "user@james.org, user2@james.org")
                .build();
        mailet.init(mailetConfig);
        InitParameters testee = RedirectMailetInitParameters.from(mailet);

        String replyTo = testee.getReplyTo();
        assertThat(replyTo).isEqualTo("user@james.org, user2@james.org");
    }
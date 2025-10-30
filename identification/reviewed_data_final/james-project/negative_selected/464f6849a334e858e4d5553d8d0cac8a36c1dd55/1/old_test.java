    public void initShouldFailWhenUnknownParameterIsConfigured() throws Exception {
        FakeMailetConfig mailetConfig = new FakeMailetConfig(MAILET_NAME, fakeMailContext);
        mailetConfig.setProperty("unknwon", "value");
        expectedException.expect(MessagingException.class);

        notifySender.init(mailetConfig);
    }
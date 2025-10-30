    public void getImapConfigurationShouldReturnSetValue() throws Exception {
        DefaultConfigurationBuilder configurationBuilder = new DefaultConfigurationBuilder();
        configurationBuilder.addProperty("enableIdle", "false");
        configurationBuilder.addProperty("idleTimeInterval", "1");
        configurationBuilder.addProperty("idleTimeIntervalUnit", "MINUTES");
        configurationBuilder.addProperty("disabledCaps", "ACL | MOVE");
        ImapConfiguration imapConfiguration = IMAPServer.getImapConfiguration(configurationBuilder);

        ImapConfiguration expectImapConfiguration = ImapConfiguration.builder()
                .enableIdle(false)
                .idleTimeInterval(1)
                .idleTimeIntervalUnit(TimeUnit.MINUTES)
                .disabledCaps(ImmutableSet.of("ACL", "MOVE"))
                .build();

        assertThat(imapConfiguration).isEqualTo(expectImapConfiguration);
    }
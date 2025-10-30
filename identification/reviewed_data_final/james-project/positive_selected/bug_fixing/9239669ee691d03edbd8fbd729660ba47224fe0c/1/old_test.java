    void provideChoiceShouldThrowWhenConfigurationIsMissing() throws Exception {
        PropertiesConfiguration configuration = new PropertiesConfiguration();
        FakePropertiesProvider noConfigurationFile = FakePropertiesProvider.builder()
            .register(NAME, configuration)
            .build();

        assertThatThrownBy(() -> module.provideChoice(noConfigurationFile))
            .isInstanceOf(ConfigurationException.class);
    }
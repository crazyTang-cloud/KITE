    void provideChoiceShouldThrowWhenConfigurationIsUnknown() {
        PropertiesConfiguration configuration = new PropertiesConfiguration();
        configuration.addProperty("blob.export.implementation", "unknown");

        FakePropertiesProvider noConfigurationFile = FakePropertiesProvider.builder()
            .register(NAME, configuration)
            .build();

        assertThatThrownBy(() -> module.provideChoice(noConfigurationFile))
            .isInstanceOf(IllegalArgumentException.class);
    }
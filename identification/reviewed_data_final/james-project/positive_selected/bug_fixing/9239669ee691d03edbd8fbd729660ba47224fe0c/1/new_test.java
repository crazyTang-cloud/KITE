    void provideChoiceShouldThrowWhenConfigurationIsMissing() throws Exception {
        PropertiesConfiguration configuration = new PropertiesConfiguration();
        FakePropertiesProvider noConfigurationFile = FakePropertiesProvider.builder()
            .register(NAME, configuration)
            .build();

        assertThat(module.provideChoice(noConfigurationFile))
            .isEqualTo(BlobExportImplChoice.localFile());
    }
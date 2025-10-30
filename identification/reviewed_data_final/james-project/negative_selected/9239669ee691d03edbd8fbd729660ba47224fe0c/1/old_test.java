    void provideChoiceShouldReturnLocalFileWhenConfigurationNotFound() throws Exception {
        FakePropertiesProvider noConfigurationFile = FakePropertiesProvider.builder().build();

        assertThat(module.provideChoice(noConfigurationFile))
            .isEqualTo(BlobExportImplChoice.localFile());
    }
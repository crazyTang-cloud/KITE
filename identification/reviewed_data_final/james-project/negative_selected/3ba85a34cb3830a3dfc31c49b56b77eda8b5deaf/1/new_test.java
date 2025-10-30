    void fromShouldReturnConfigurationWithDefaultValueWhenPeriodIsMissing() {
        PropertiesConfiguration configuration = new PropertiesConfiguration();

        assertThat(PeriodicalHealthChecksConfiguration.from(configuration)).isEqualTo(PeriodicalHealthChecksConfiguration.builder()
            .period(DEFAULT_CONFIGURATION.getPeriod())
            .build());
    }
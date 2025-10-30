    public static PeriodicalHealthChecksConfiguration from(Configuration configuration) {
        return builder()
            .period(Duration.parse(configuration.getString(HEALTH_CHECK_PERIOD, DEFAULT_HEALTH_CHECK_PERIOD)))
            .build();
    }
    public static PeriodicalHealthChecksConfiguration from(Configuration configuration) {
        return builder()
            .period(DurationParser.parse(configuration.getString(HEALTH_CHECK_PERIOD, DEFAULT_HEALTH_CHECK_PERIOD)))
            .build();
    }
    public static Optional<Sensor> skipRecordSensor(final String threadId,
                                                    final StreamsMetricsImpl streamsMetrics) {
        if (streamsMetrics.version() == Version.FROM_100_TO_24) {
            return Optional.of(invocationRateAndCountSensor(
                threadId,
                SKIP_RECORD,
                SKIP_RECORD_RATE_DESCRIPTION,
                SKIP_RECORD_TOTAL_DESCRIPTION,
                RecordingLevel.INFO,
                streamsMetrics
            ));
        }
        return Optional.empty();
    }
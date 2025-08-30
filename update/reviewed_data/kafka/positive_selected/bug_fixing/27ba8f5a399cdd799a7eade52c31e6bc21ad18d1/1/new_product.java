    public static Sensor skipRecordSensor(final String threadId,
                                          final StreamsMetricsImpl streamsMetrics) {
        if (streamsMetrics.version() == Version.FROM_100_TO_24) {
            return invocationRateAndCountSensor(
                threadId,
                SKIP_RECORD,
                SKIP_RECORD_RATE_DESCRIPTION,
                SKIP_RECORD_TOTAL_DESCRIPTION,
                RecordingLevel.INFO,
                streamsMetrics
            );
        }
        return emptySensor(threadId, SKIP_RECORD, RecordingLevel.INFO, streamsMetrics);
    }
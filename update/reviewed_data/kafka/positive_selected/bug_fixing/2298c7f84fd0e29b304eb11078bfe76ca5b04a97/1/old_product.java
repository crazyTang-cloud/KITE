    public static Sensor skipRecordSensor(final String threadId, final StreamsMetricsImpl streamsMetrics) {
        final Sensor skippedRecordsSensor =
            streamsMetrics.threadLevelSensor(threadId, SKIP_RECORD, Sensor.RecordingLevel.INFO);
        addInvocationRateAndCountToSensor(
            skippedRecordsSensor,
            THREAD_LEVEL_GROUP,
            streamsMetrics.threadLevelTagMap(threadId),
            SKIP_RECORD,
            SKIP_RECORD_TOTAL_DESCRIPTION,
            SKIP_RECORD_RATE_DESCRIPTION
        );
        return skippedRecordsSensor;
    }
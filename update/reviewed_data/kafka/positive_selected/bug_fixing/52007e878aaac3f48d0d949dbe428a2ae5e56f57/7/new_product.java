    public static Sensor punctuateSensor(final String threadId, final StreamsMetricsImpl streamsMetrics) {
        final Sensor punctuateSensor = streamsMetrics.threadLevelSensor(threadId, PUNCTUATE, Sensor.RecordingLevel.INFO);
        final Map<String, String> tagMap = streamsMetrics.threadLevelTagMap(threadId);
        addAvgAndMaxToSensor(punctuateSensor, THREAD_LEVEL_GROUP, tagMap, PUNCTUATE_LATENCY);
        addInvocationRateAndCountToSensor(
            punctuateSensor,
            THREAD_LEVEL_GROUP,
            tagMap,
            PUNCTUATE,
            PUNCTUATE_TOTAL_DESCRIPTION,
            PUNCTUATE_RATE_DESCRIPTION
        );
        return punctuateSensor;
    }
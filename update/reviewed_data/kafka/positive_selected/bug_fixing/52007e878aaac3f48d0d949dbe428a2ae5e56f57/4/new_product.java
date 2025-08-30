    public static Sensor processSensor(final String threadId, final StreamsMetricsImpl streamsMetrics) {
        final Sensor processSensor = streamsMetrics.threadLevelSensor(threadId, PROCESS, Sensor.RecordingLevel.INFO);
        final Map<String, String> tagMap = streamsMetrics.threadLevelTagMap(threadId);
        addAvgAndMaxToSensor(processSensor, THREAD_LEVEL_GROUP, tagMap, PROCESS_LATENCY);
        addInvocationRateAndCountToSensor(
            processSensor,
            THREAD_LEVEL_GROUP,
            tagMap,
            PROCESS,
            PROCESS_TOTAL_DESCRIPTION,
            PROCESS_RATE_DESCRIPTION
        );
        return processSensor;
    }
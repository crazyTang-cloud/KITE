    public static Sensor processSensor(final StreamsMetricsImpl streamsMetrics) {
        final Sensor processSensor = streamsMetrics.threadLevelSensor(PROCESS, Sensor.RecordingLevel.INFO);
        final Map<String, String> tagMap = streamsMetrics.threadLevelTagMap();
        addAvgAndMaxToSensor(processSensor, THREAD_LEVEL_GROUP, tagMap, PROCESS_LATENCY);
        addInvocationRateAndCountToSensor(processSensor,
                                  THREAD_LEVEL_GROUP,
                                  tagMap,
                                  PROCESS,
                                  PROCESS_TOTAL_DESCRIPTION,
                                  PROCESS_RATE_DESCRIPTION);

        return processSensor;
    }
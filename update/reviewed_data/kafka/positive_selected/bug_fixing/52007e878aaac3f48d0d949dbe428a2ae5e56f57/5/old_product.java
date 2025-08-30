    public static Sensor pollSensor(final StreamsMetricsImpl streamsMetrics) {
        final Sensor pollSensor = streamsMetrics.threadLevelSensor(POLL, Sensor.RecordingLevel.INFO);
        final Map<String, String> tagMap = streamsMetrics.threadLevelTagMap();
        addAvgAndMaxToSensor(pollSensor, THREAD_LEVEL_GROUP, tagMap, POLL_LATENCY);
        addInvocationRateAndCountToSensor(pollSensor,
                                  THREAD_LEVEL_GROUP,
                                  tagMap,
                                  POLL,
                                  POLL_TOTAL_DESCRIPTION,
                                  POLL_RATE_DESCRIPTION);
        return pollSensor;
    }
    public static Sensor commitSensor(final StreamsMetricsImpl streamsMetrics) {
        final Sensor commitSensor = streamsMetrics.threadLevelSensor(COMMIT, Sensor.RecordingLevel.INFO);
        final Map<String, String> tagMap = streamsMetrics.threadLevelTagMap();
        addAvgAndMaxToSensor(commitSensor, THREAD_LEVEL_GROUP, tagMap, COMMIT_LATENCY);
        addInvocationRateAndCountToSensor(commitSensor,
                                  THREAD_LEVEL_GROUP,
                                  tagMap,
                                  COMMIT,
                                  COMMIT_TOTAL_DESCRIPTION,
                                  COMMIT_RATE_DESCRIPTION);
        return commitSensor;
    }
    public static Sensor commitSensor(final String threadId, final StreamsMetricsImpl streamsMetrics) {
        final Sensor commitSensor = streamsMetrics.threadLevelSensor(threadId, COMMIT, Sensor.RecordingLevel.INFO);
        final Map<String, String> tagMap = streamsMetrics.threadLevelTagMap(threadId);
        addAvgAndMaxToSensor(commitSensor, THREAD_LEVEL_GROUP, tagMap, COMMIT_LATENCY);
        addInvocationRateAndCountToSensor(
            commitSensor,
            THREAD_LEVEL_GROUP,
            tagMap,
            COMMIT,
            COMMIT_TOTAL_DESCRIPTION,
            COMMIT_RATE_DESCRIPTION
        );
        return commitSensor;
    }
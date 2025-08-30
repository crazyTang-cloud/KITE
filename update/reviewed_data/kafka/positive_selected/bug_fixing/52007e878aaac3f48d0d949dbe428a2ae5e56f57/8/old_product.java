    public static Sensor commitOverTasksSensor(final StreamsMetricsImpl streamsMetrics) {
        final Sensor commitOverTasksSensor = streamsMetrics.threadLevelSensor(COMMIT, Sensor.RecordingLevel.DEBUG);
        final Map<String, String> tagMap = streamsMetrics.threadLevelTagMap(TASK_ID_TAG, ROLLUP_VALUE);
        addAvgAndMaxToSensor(commitOverTasksSensor,
                     TASK_LEVEL_GROUP,
                     tagMap,
                     COMMIT_LATENCY);
        addInvocationRateAndCountToSensor(commitOverTasksSensor,
                                  TASK_LEVEL_GROUP,
                                  tagMap,
                                  COMMIT,
                                  COMMIT_OVER_TASKS_TOTAL_DESCRIPTION,
                                  COMMIT_OVER_TASKS_RATE_DESCRIPTION);

        return commitOverTasksSensor;
    }
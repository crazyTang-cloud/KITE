    public static Sensor commitOverTasksSensor(final String threadId,
                                                         final StreamsMetricsImpl streamsMetrics) {
        if (streamsMetrics.version() == Version.FROM_100_TO_24) {
            final Sensor commitOverTasksSensor =
                streamsMetrics.threadLevelSensor(threadId, COMMIT, Sensor.RecordingLevel.DEBUG);
            final Map<String, String> tagMap = streamsMetrics.taskLevelTagMap(threadId, ROLLUP_VALUE);
            addAvgAndMaxToSensor(
                commitOverTasksSensor,
                TASK_LEVEL_GROUP,
                tagMap,
                COMMIT_LATENCY,
                COMMIT_OVER_TASKS_AVG_LATENCY_DESCRIPTION,
                COMMIT_OVER_TASKS_MAX_LATENCY_DESCRIPTION
            );
            addInvocationRateAndCountToSensor(
                commitOverTasksSensor,
                TASK_LEVEL_GROUP,
                tagMap,
                COMMIT,
                COMMIT_OVER_TASKS_RATE_DESCRIPTION,
                COMMIT_OVER_TASKS_TOTAL_DESCRIPTION
            );
            return commitOverTasksSensor;
        }
        return emptySensor(threadId, COMMIT, RecordingLevel.DEBUG, streamsMetrics);
    }
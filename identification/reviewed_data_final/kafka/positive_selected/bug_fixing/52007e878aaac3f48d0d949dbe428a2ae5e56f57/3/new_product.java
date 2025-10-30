    public static Sensor closeTaskSensor(final String threadId, final StreamsMetricsImpl streamsMetrics) {
        final Sensor closeTaskSensor = streamsMetrics.threadLevelSensor(threadId, CLOSE_TASK, RecordingLevel.INFO);
        addInvocationRateAndCountToSensor(
            closeTaskSensor,
            THREAD_LEVEL_GROUP,
            streamsMetrics.threadLevelTagMap(threadId),
            CLOSE_TASK,
            CLOSE_TASK_TOTAL_DESCRIPTION,
            CLOSE_TASK_RATE_DESCRIPTION
        );
        return closeTaskSensor;
    }
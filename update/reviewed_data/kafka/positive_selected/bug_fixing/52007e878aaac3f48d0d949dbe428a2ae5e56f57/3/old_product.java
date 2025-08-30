    public static Sensor closeTaskSensor(final StreamsMetricsImpl streamsMetrics) {
        final Sensor closeTaskSensor = streamsMetrics.threadLevelSensor(CLOSE_TASK, RecordingLevel.INFO);
        addInvocationRateAndCountToSensor(closeTaskSensor,
                                  THREAD_LEVEL_GROUP,
                                  streamsMetrics.threadLevelTagMap(),
                                  CLOSE_TASK,
                                  CLOSE_TASK_TOTAL_DESCRIPTION,
                                  CLOSE_TASK_RATE_DESCRIPTION);
        return closeTaskSensor;
    }
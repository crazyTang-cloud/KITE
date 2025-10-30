    public static Sensor createTaskSensor(final StreamsMetricsImpl streamsMetrics) {
        final Sensor createTaskSensor = streamsMetrics.threadLevelSensor(CREATE_TASK, RecordingLevel.INFO);
        addInvocationRateAndCountToSensor(createTaskSensor,
                                  THREAD_LEVEL_GROUP,
                                  streamsMetrics.threadLevelTagMap(),
                                  CREATE_TASK,
                                  CREATE_TASK_TOTAL_DESCRIPTION,
                                  CREATE_TASK_RATE_DESCRIPTION);
        return createTaskSensor;
    }
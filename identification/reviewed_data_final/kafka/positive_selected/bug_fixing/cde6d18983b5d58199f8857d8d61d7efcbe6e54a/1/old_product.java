    public void addStatistics(final String segmentName,
                              final Statistics statistics,
                              final StreamsMetricsImpl streamsMetrics,
                              final TaskId taskId) {
        if (!isInitialized) {
            initSensors(streamsMetrics, taskId);
            this.taskId = taskId;
            this.streamsMetrics = streamsMetrics;
            isInitialized = true;
        }
        if (this.taskId != taskId) {
            throw new IllegalStateException("Statistics of store \"" + segmentName + "\" for task " + taskId
                + " cannot be added to metrics recorder for task " + this.taskId + ". This is a bug in Kafka Streams.");
        }
        if (statisticsToRecord.isEmpty()) {
            logger.debug(
                "Adding metrics recorder of task {} to metrics recording trigger",
                taskId
            );
            streamsMetrics.rocksDBMetricsRecordingTrigger().addMetricsRecorder(this);
        } else if (statisticsToRecord.containsKey(segmentName)) {
            throw new IllegalStateException("Statistics for store \"" + segmentName + "\" of task " + taskId +
                " has been already added. This is a bug in Kafka Streams.");
        }
        statistics.setStatsLevel(StatsLevel.EXCEPT_DETAILED_TIMERS);
        logger.debug("Adding statistics for store {} of task {}", segmentName, taskId);
        statisticsToRecord.put(segmentName, statistics);
    }
    public void shouldFlushRecordCollectorOnFlushState() throws Exception {
        final AtomicBoolean flushed = new AtomicBoolean(false);
        final NoOpRecordCollector recordCollector = new NoOpRecordCollector() {
            @Override
            public void flush() {
                flushed.set(true);
            }
        };
        final StreamsMetrics streamsMetrics = new MockStreamsMetrics(new Metrics());
        final StreamTask streamTask = new StreamTask(taskId00, "appId", partitions, topology, consumer,
                                                     changelogReader, createConfig(baseDir), streamsMetrics,
                                                     stateDirectory, testCache, time, recordCollector);
        streamTask.flushState();
        assertTrue(flushed.get());
    }
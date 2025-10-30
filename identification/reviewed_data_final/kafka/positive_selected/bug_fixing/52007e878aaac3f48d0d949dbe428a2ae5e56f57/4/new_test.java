    public void shouldGetProcessSensor() {
        final String operation = "process";
        final String operationLatency = operation + StreamsMetricsImpl.LATENCY_SUFFIX;
        final String totalDescription = "The total number of process calls";
        final String rateDescription = "The average per-second number of process calls";
        mockStatic(StreamsMetricsImpl.class);
        expect(streamsMetrics.threadLevelSensor(THREAD_ID, operation, RecordingLevel.INFO)).andReturn(dummySensor);
        expect(streamsMetrics.threadLevelTagMap(THREAD_ID)).andReturn(dummyTagMap);
        StreamsMetricsImpl.addInvocationRateAndCountToSensor(
            dummySensor, THREAD_LEVEL_GROUP, dummyTagMap, operation, totalDescription, rateDescription);
        StreamsMetricsImpl.addAvgAndMaxToSensor(
            dummySensor, THREAD_LEVEL_GROUP, dummyTagMap, operationLatency);

        replayAll();
        replay(StreamsMetricsImpl.class);

        final Sensor sensor = ThreadMetrics.processSensor(THREAD_ID, streamsMetrics);

        verifyAll();
        verify(StreamsMetricsImpl.class);

        assertThat(sensor, is(dummySensor));
    }
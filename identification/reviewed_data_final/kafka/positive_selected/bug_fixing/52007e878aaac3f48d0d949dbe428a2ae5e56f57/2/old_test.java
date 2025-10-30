    public void shouldGetCommitSensor() {
        final String operation = "commit";
        final String operationLatency = operation + StreamsMetricsImpl.LATENCY_SUFFIX;
        final String totalDescription = "The total number of commit calls";
        final String rateDescription = "The average per-second number of commit calls";
        mockStatic(StreamsMetricsImpl.class);
        expect(streamsMetrics.threadLevelSensor(operation, RecordingLevel.INFO)).andReturn(dummySensor);
        expect(streamsMetrics.threadLevelTagMap()).andReturn(dummyTagMap);
        StreamsMetricsImpl.addInvocationRateAndCountToSensor(
            dummySensor, THREAD_LEVEL_GROUP, dummyTagMap, operation, totalDescription, rateDescription);
        StreamsMetricsImpl.addAvgAndMaxToSensor(
            dummySensor, THREAD_LEVEL_GROUP, dummyTagMap, operationLatency);

        replayAll();
        replay(StreamsMetricsImpl.class);

        final Sensor sensor = ThreadMetrics.commitSensor(streamsMetrics);

        verifyAll();
        verify(StreamsMetricsImpl.class);

        assertThat(sensor, is(dummySensor));
    }
    public void shouldGetCloseTaskSensor() {
        final String operation = "task-closed";
        final String totalDescription = "The total number of closed tasks";
        final String rateDescription = "The average per-second number of closed tasks";
        mockStatic(StreamsMetricsImpl.class);
        expect(streamsMetrics.threadLevelSensor(operation, RecordingLevel.INFO)).andReturn(dummySensor);
        expect(streamsMetrics.threadLevelTagMap()).andReturn(dummyTagMap);
        StreamsMetricsImpl.addInvocationRateAndCountToSensor(
            dummySensor, THREAD_LEVEL_GROUP, dummyTagMap, operation, totalDescription, rateDescription);

        replayAll();
        replay(StreamsMetricsImpl.class);

        final Sensor sensor = ThreadMetrics.closeTaskSensor(streamsMetrics);

        verifyAll();
        verify(StreamsMetricsImpl.class);

        assertThat(sensor, is(dummySensor));
    }
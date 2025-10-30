    public void shouldGetCommitOverTasksSensor() {
        if (builtInMetricsVersion == Version.FROM_100_TO_24) {
            final String operation = "commit";
            final String operationLatency = operation + StreamsMetricsImpl.LATENCY_SUFFIX;
            final String totalDescription =
                "The total number of calls to commit over all tasks assigned to one stream thread";
            final String rateDescription =
                "The average per-second number of calls to commit over all tasks assigned to one stream thread";
            final String avgLatencyDescription =
                "The average commit latency over all tasks assigned to one stream thread";
            final String maxLatencyDescription =
                "The maximum commit latency over all tasks assigned to one stream thread";
            expect(streamsMetrics.threadLevelSensor(THREAD_ID, operation, RecordingLevel.DEBUG))
                .andReturn(expectedSensor);
            expect(streamsMetrics.taskLevelTagMap(THREAD_ID, ROLLUP_VALUE)).andReturn(tagMap);
            StreamsMetricsImpl.addInvocationRateAndCountToSensor(
                expectedSensor, TASK_LEVEL_GROUP,
                tagMap,
                operation,
                rateDescription, totalDescription
            );
            StreamsMetricsImpl.addAvgAndMaxToSensor(
                expectedSensor,
                TASK_LEVEL_GROUP,
                tagMap,
                operationLatency,
                avgLatencyDescription,
                maxLatencyDescription
            );
        }
        replay(StreamsMetricsImpl.class, streamsMetrics);

        final Optional<Sensor> sensor = ThreadMetrics.commitOverTasksSensor(THREAD_ID, streamsMetrics);

        verify(StreamsMetricsImpl.class, streamsMetrics);
        if (builtInMetricsVersion == Version.FROM_100_TO_24) {
            assertThat(sensor.orElse(null), is(expectedSensor));
        } else {
            assertFalse(sensor.isPresent());
        }
    }
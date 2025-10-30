    public void shouldGetSkipRecordSensor() {
        if (builtInMetricsVersion == Version.FROM_100_TO_24) {
            final String operation = "skipped-records";
            final String totalDescription = "The total number of skipped records";
            final String rateDescription = "The average per-second number of skipped records";
            expect(streamsMetrics.threadLevelSensor(THREAD_ID, operation, RecordingLevel.INFO)).andReturn(expectedSensor);
            expect(streamsMetrics.threadLevelTagMap(THREAD_ID)).andReturn(tagMap);
            StreamsMetricsImpl.addInvocationRateAndCountToSensor(
                expectedSensor,
                threadLevelGroup,
                tagMap,
                operation,
                rateDescription, totalDescription
            );
        }
        replay(StreamsMetricsImpl.class, streamsMetrics);

        final Optional<Sensor> sensor = ThreadMetrics.skipRecordSensor(THREAD_ID, streamsMetrics);

        verify(StreamsMetricsImpl.class, streamsMetrics);

        if (builtInMetricsVersion == Version.FROM_100_TO_24) {
            assertThat(sensor.orElse(null), is(expectedSensor));
        } else {
            assertFalse(sensor.isPresent());
        }
    }
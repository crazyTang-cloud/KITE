    public void shouldGetHitRatioSensorWithBuiltInMetricsVersionCurrent() {
        final String hitRatio = "hit-ratio";
        mockStatic(StreamsMetricsImpl.class);
        setUpStreamsMetrics(Version.LATEST, hitRatio);
        replay(streamsMetrics);
        replay(StreamsMetricsImpl.class);

        final Sensor sensor = NamedCacheMetrics.hitRatioSensor(streamsMetrics, THREAD_ID, TASK_ID, STORE_NAME);

        verifyResult(sensor);
    }
    public static Sensor throttleTimeSensor(Metrics metrics) {
        String metricGrpName = SenderMetrics.METRIC_GROUP_NAME;
        Sensor produceThrottleTimeSensor = metrics.sensor("produce-throttle-time");
        produceThrottleTimeSensor.add(metrics.metricName("produce-throttle-time-avg",
                metricGrpName, "The average throttle time in ms"), new Avg());
        produceThrottleTimeSensor.add(metrics.metricName("produce-throttle-time-max",
                metricGrpName, "The maximum throttle time in ms"), new Max());
        return produceThrottleTimeSensor;
    }
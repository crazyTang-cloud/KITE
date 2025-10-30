    public static Sensor throttleTimeSensor(Metrics metrics, SenderMetricsRegistry metricsRegistry) {
        Sensor produceThrottleTimeSensor = metrics.sensor("produce-throttle-time");
        MetricName m = metrics.metricInstance(metricsRegistry.produceThrottleTimeAvg);
        produceThrottleTimeSensor.add(m, new Avg());
        m = metrics.metricInstance(metricsRegistry.produceThrottleTimeMax);
        produceThrottleTimeSensor.add(m, new Max());
        return produceThrottleTimeSensor;
    }
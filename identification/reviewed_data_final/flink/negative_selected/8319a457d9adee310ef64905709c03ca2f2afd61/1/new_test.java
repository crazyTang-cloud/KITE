	public void testIsShutdown() {
		MetricRegistry metricRegistry = new MetricRegistry(MetricRegistryConfiguration.defaultMetricRegistryConfiguration());
		
		Assert.assertFalse(metricRegistry.isShutdown());
		
		metricRegistry.shutdown();
		
		Assert.assertTrue(metricRegistry.isShutdown());
	}
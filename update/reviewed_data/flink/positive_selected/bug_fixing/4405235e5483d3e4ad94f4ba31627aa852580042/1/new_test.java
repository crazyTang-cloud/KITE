	public void testHeapCutoff() {
		Configuration conf = new Configuration();
		conf.setDouble(ConfigConstants.CONTAINERED_HEAP_CUTOFF_RATIO, 0.15);
		conf.setInteger(ConfigConstants.CONTAINERED_HEAP_CUTOFF_MIN, 384);

		Assert.assertEquals(616, Utils.calculateHeapSize(1000, conf) );
		Assert.assertEquals(8500, Utils.calculateHeapSize(10000, conf) );

		// test different configuration
		Assert.assertEquals(3400, Utils.calculateHeapSize(4000, conf));

		conf.setString(ConfigConstants.CONTAINERED_HEAP_CUTOFF_MIN, "1000");
		conf.setString(ConfigConstants.CONTAINERED_HEAP_CUTOFF_RATIO, "0.1");
		Assert.assertEquals(3000, Utils.calculateHeapSize(4000, conf));

		conf.setString(ConfigConstants.CONTAINERED_HEAP_CUTOFF_RATIO, "0.5");
		Assert.assertEquals(2000, Utils.calculateHeapSize(4000, conf));

		conf.setString(ConfigConstants.CONTAINERED_HEAP_CUTOFF_RATIO, "1");
		Assert.assertEquals(0, Utils.calculateHeapSize(4000, conf));

		// test also deprecated keys
		conf = new Configuration();
		conf.setDouble(ConfigConstants.YARN_HEAP_CUTOFF_RATIO, 0.15);
		conf.setInteger(ConfigConstants.YARN_HEAP_CUTOFF_MIN, 384);

		Assert.assertEquals(616, Utils.calculateHeapSize(1000, conf) );
		Assert.assertEquals(8500, Utils.calculateHeapSize(10000, conf) );
	}
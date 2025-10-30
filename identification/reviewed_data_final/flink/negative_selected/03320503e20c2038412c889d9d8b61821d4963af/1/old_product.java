	public void open(final Configuration parameters) throws Exception {
		super.open(parameters);

		final TopologyContext topologyContext = StormWrapperSetupHelper.convertToTopologyContext(
				(StreamingRuntimeContext)super.runtimeContext, false);
		flinkCollector = new TimestampedCollector<OUT>(output);
		OutputCollector stormCollector = null;

		if (this.numberOfAttributes != -1) {
			stormCollector = new OutputCollector(new StormBoltCollector<OUT>(
					this.numberOfAttributes, flinkCollector));
		}

		this.bolt.prepare(null, topologyContext, stormCollector);
	}
	public void testUnknowSpout() {
		FlinkTopologyBuilder builder = new FlinkTopologyBuilder();
		builder.setSpout("spout", new TestSpout());
		builder.setBolt("bolt", new TestBolt()).shuffleGrouping("unknown");
		builder.createTopology();
	}
	public void testOpen() throws Exception {
		final IRichBolt bolt = mock(IRichBolt.class);

		final StormOutputFieldsDeclarer declarer = new StormOutputFieldsDeclarer();
		declarer.declare(new Fields("dummy"));
		PowerMockito.whenNew(StormOutputFieldsDeclarer.class).withNoArguments().thenReturn(declarer);

		final StormBoltWrapper<Object, Object> wrapper = new StormBoltWrapper<Object, Object>(bolt);
		wrapper.setup(mock(Output.class), mock(StreamingRuntimeContext.class));

		wrapper.open(mock(Configuration.class));

		verify(bolt).prepare(any(Map.class), any(TopologyContext.class), any(OutputCollector.class));
	}
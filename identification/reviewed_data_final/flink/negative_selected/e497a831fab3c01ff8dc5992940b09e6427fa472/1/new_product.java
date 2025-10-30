	public void emitDirect(final int taskId, final String streamId,
			final Collection<backtype.storm.tuple.Tuple> anchors, final List<Object> tuple) {
		throw new UnsupportedOperationException("Direct emit is not supported by Flink");
	}
	public void advanceSequenceNumberTo(KinesisStreamShard streamShard, SequenceNumber sequenceNum) {
		if (!assignedShardsWithStartingSequenceNum.containsKey(streamShard)) {
			throw new IllegalArgumentException("Can't advance sequence number on a shard we are not going to read.");
		}
		assignedShardsWithStartingSequenceNum.put(streamShard, sequenceNum);
	}
	public void testAdvanceSequenceNumberOnNotOwnedShard() {
		exception.expect(IllegalArgumentException.class);
		exception.expectMessage("Can't advance sequence number on a shard we are not going to read.");

		List<KinesisStreamShard> fakeCompleteListOfShards = ReferenceKinesisShardTopologies.flatTopologyWithFourOpenShards();
		List<KinesisStreamShard> assignedShardsToThisFetcher = fakeCompleteListOfShards.subList(0,1);

		KinesisDataFetcher fetcherUnderTest = new KinesisDataFetcher(assignedShardsToThisFetcher, new Properties(), "fake-task-name");

		// advance the fetcher on a shard that it does not own
		fetcherUnderTest.advanceSequenceNumberTo(fakeCompleteListOfShards.get(2), new SequenceNumber("fake-seq-num"));
	}
	public void testSelectChannelsLength() {
		assertEquals(1,
				shufflePartitioner.selectChannels(streamRecord, 1).length);
		assertEquals(1,
				shufflePartitioner.selectChannels(streamRecord, 2).length);
		assertEquals(1,
				shufflePartitioner.selectChannels(streamRecord, 1024).length);
	}
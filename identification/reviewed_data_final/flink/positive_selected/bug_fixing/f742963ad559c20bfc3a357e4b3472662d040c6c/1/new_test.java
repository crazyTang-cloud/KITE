	public void testSelectChannels() {
		int[] first = new int[] { 0 };
		int[] second = new int[] { 0, 1 };
		int[] sixth = new int[] { 0, 1, 2, 3, 4, 5 };

		assertArrayEquals(first, broadcastPartitioner1.selectChannels(streamRecord, 1));
		assertArrayEquals(second, broadcastPartitioner2.selectChannels(streamRecord, 2));
		assertArrayEquals(sixth, broadcastPartitioner3.selectChannels(streamRecord, 6));
	}
	public void channelSelect() {

		StringRecord dummyRecord = new StringRecord("abc");
		DefaultChannelSelector<StringRecord> selector = new DefaultChannelSelector<StringRecord>();
		// Test with two channels
		boolean[] numberOfChannels = { false, false };
		selector.selectChannels(dummyRecord, numberOfChannels);
		Assert.assertEquals(true, numberOfChannels[1]);
		numberOfChannels[1] = false;
		selector.selectChannels(dummyRecord, numberOfChannels);
		Assert.assertEquals(true, numberOfChannels[0]);
		numberOfChannels[0] = false;
		selector.selectChannels(dummyRecord, numberOfChannels);
		Assert.assertEquals(true, numberOfChannels[1]);
		// Test with channel number 0
		boolean[] noChannels = {};
		selector.selectChannels(dummyRecord, noChannels);

	}
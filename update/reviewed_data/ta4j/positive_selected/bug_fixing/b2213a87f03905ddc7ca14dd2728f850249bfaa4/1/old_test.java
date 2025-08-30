	public void testIndicatorShouldRetrieveTickVolume() {
		for (int i = 0; i < 10; i++) {
			assertEquals((double) volumeIndicator.getValue(i), timeSeries.getTick(i).getVolume());
		}
	}
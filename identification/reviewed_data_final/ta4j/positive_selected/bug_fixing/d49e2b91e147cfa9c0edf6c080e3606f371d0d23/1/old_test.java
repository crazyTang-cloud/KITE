	public void testIndicatorShouldRetrieveTickPreviousPrice() {
		for (int i = 0; i < 10; i++) {
			assertEquals(previousPriceIndicator.getValue(i), timeSeries.getTick(i).getPreviousPrice());
		}
	}
	public void testIndicatorShouldRetrieveTickPreviousPrice() {
		assertEquals(previousPriceIndicator.getValue(0), timeSeries.getTick(0).getClosePrice());
		for (int i = 1; i < 10; i++) {
			assertEquals(previousPriceIndicator.getValue(i), timeSeries.getTick(i-1).getClosePrice());
		}
	}
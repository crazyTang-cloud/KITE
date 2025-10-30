	public void testIndexGreatterThanTheIndicatorLenghtShouldThrowException() {
		WilliamsRIndicator wr = new WilliamsRIndicator(new ClosePriceIndicator(data), 100, new MaxPriceIndicator(data),
				new MinPriceIndicator(data));
		wr.getValue(13);
	}
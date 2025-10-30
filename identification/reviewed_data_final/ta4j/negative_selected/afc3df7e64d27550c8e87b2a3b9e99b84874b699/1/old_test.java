	public void testWilliamsRUsingTimeFrame5UsingClosePrice() throws Exception {
		WilliamsRIndicator wr = new WilliamsRIndicator(new ClosePriceIndicator(data), 5, new MaxPriceIndicator(data),
				new MinPriceIndicator(data));

		assertThat(wr.getValue(4)).isEqualTo(-47.22, TATestsUtils.SHORT_OFFSET);
		assertThat(wr.getValue(5)).isEqualTo(-54.55, TATestsUtils.SHORT_OFFSET);
		assertThat(wr.getValue(6)).isEqualTo(-78.57, TATestsUtils.SHORT_OFFSET);
		assertThat(wr.getValue(7)).isEqualTo(-47.62, TATestsUtils.SHORT_OFFSET);
		assertThat(wr.getValue(8)).isEqualTo(-25.00, TATestsUtils.SHORT_OFFSET);
		assertThat(wr.getValue(9)).isEqualTo(-5.26, TATestsUtils.SHORT_OFFSET);
		assertThat(wr.getValue(10)).isEqualTo(-13.95, TATestsUtils.SHORT_OFFSET);

	}
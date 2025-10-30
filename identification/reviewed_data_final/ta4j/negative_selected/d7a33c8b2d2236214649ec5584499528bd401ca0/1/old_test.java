	public void testRunMethod() {
		TimeSeriesSlicer slicer = new RegularSlicer(series, new Period().withYears(2000));
		Runner runner = new ShortSellRunner(slicer, strategy);
		List<Trade> trades = runner.run(0);
		assertEquals(3, trades.size());

		assertEquals(new Operation(2, OperationType.BUY), trades.get(0).getEntry());
		assertEquals(new Operation(4, OperationType.SELL), trades.get(0).getExit());

		assertEquals(new Operation(4, OperationType.SELL), trades.get(1).getEntry());
		System.out.println(trades.get(1));
		assertEquals(new Operation(6, OperationType.BUY), trades.get(1).getExit());

		assertEquals(new Operation(6, OperationType.BUY), trades.get(2).getEntry());
		assertEquals(new Operation(7, OperationType.SELL), trades.get(2).getExit());
	}
	public void getPeriodTest() {
		assertEquals(new Period(ticks.get(1).getDate().getMillis() - ticks.get(0).getDate().getMillis()), defaultSeries
				.getPeriod());
	}
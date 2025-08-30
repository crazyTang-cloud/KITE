	public void getPeriodTest() {
		assertEquals(new Period(ticks.get(1).getEndTime().getMillis() - ticks.get(0).getEndTime().getMillis()), defaultSeries
				.getPeriod());
	}
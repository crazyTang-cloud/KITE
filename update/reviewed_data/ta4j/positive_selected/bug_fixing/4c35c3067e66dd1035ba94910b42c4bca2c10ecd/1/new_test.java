    public void bestShouldBeAlwaysOperateOnProfit() {
        MockTimeSeries series = new MockTimeSeries(6.0, 9.0, 6.0, 6.0);
        Strategy bestStrategy = new TotalProfitCriterion().chooseBest(series, strategies);
        assertEquals(alwaysStrategy, bestStrategy);
    }
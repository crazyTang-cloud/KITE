    public void bestShouldBeAlwaysOperateOnProfit() {
        MockTimeSeries series = new MockTimeSeries(6.0, 9.0, 6.0, 6.0);
        Decision decision = new TotalProfitCriterion().chooseBest(series, strategies);
        assertEquals(alwaysStrategy, decision.getStrategy());
    }
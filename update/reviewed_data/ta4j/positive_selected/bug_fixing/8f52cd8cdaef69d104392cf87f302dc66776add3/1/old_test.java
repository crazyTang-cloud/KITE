    public void calculateWithNoTrades() {
        MockTimeSeries series = new MockTimeSeries(100, 95, 100, 80, 85, 70);

        AnalysisCriterion buyAndHold = new VersusBuyAndHoldCriterion(new TotalProfitCriterion());
        assertEquals(1 / 0.7, buyAndHold.calculate(series, new TradingRecord(OrderType.BUY)), TATestsUtils.TA_OFFSET);
    }
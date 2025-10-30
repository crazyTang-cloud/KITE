    public void cashFlowBuyWithOnlyOneTrade() {
        TimeSeries sampleTimeSeries = new MockTimeSeries(1d, 2d);

        List<Trade> trades = new ArrayList<Trade>();
        trades.add(new Trade(new Operation(0, OperationType.BUY), new Operation(1, OperationType.SELL)));

        CashFlow cashFlow = new CashFlow(sampleTimeSeries, trades);

        assertThat(cashFlow.getValue(0)).isEqualTo(1d);
        assertThat(cashFlow.getValue(1)).isEqualTo(2d);
    }
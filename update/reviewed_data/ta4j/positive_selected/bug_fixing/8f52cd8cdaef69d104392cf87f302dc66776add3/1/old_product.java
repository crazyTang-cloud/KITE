    public double calculate(TimeSeries series, Trade trade) {
        TradingRecord fakeRecord = new TradingRecord(Order.OrderType.BUY);
        fakeRecord.operate(series.getBegin());
        fakeRecord.operate(series.getEnd());

        return criterion.calculate(series, trade) / criterion.calculate(series, fakeRecord);
    }
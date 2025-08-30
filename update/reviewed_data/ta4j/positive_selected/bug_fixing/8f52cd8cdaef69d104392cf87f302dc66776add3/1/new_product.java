    public double calculate(TimeSeries series, Trade trade) {
        TradingRecord fakeRecord = new TradingRecord();
        fakeRecord.operate(series.getBegin());
        fakeRecord.operate(series.getEnd());

        return criterion.calculate(series, trade) / criterion.calculate(series, fakeRecord);
    }
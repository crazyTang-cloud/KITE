    public Num calculate(TimeSeries series, Trade trade) {
        if (trade != null && trade.getEntry() != null && trade.getExit() != null) {
            CashFlow cashFlow = new CashFlow(series, trade);
            return calculateMaximumDrawdown(series, cashFlow);
        }
        return series.numOf(0);
    }
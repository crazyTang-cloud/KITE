    public Num calculate(TimeSeries series, Trade trade) {
        if (trade != null && trade.getEntry() != null && trade.getExit() != null) {
            CashFlow cashFlow = new CashFlow(series, trade);
            Num maximumDrawdown = calculateMaximumDrawdown(series, cashFlow);
            return maximumDrawdown;
        }
        return series.numOf(0);
    }
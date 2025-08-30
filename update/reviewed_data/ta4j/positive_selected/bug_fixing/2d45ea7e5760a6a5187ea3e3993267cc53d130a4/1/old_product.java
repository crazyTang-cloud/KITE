    public TradingRecord run(Strategy strategy, OrderType orderType, Decimal amount, Boolean withEntryPrice) {

        log.trace("Running strategy: {} (starting with {})", strategy, orderType);
        TradingRecord tradingRecord = new TradingRecord(orderType);
        for (int i = beginIndex; i <= endIndex; i++) {
            // For each tick in the sub-series...       
            if (strategy.shouldOperate(i, tradingRecord)) {
                tradingRecord.operate(i, getEntryPrice(i, withEntryPrice), amount);
            }
        }

        if (!tradingRecord.isClosed()) {
            // If the last trade is still opened, we search out of the end index.
            // May works if the current series is a sub-series (but not the last sub-series).
            for (int i = endIndex + 1; i < ticks.size(); i++) {
                // For each tick out of sub-series bound...
                // --> Trying to close the last trade
                
                if (strategy.shouldOperate(i, tradingRecord)) {
                    tradingRecord.operate(i, getEntryPrice(i, withEntryPrice), amount);
                    break;
                }
            }
        }
        return tradingRecord;
    }
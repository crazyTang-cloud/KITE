    public boolean isSatisfied(int index, TradingRecord tradingRecord) {
        boolean satisfied = false;
        // No trading history or no trade opened, no loss
        if (tradingRecord != null) {
            Trade currentTrade = tradingRecord.getCurrentTrade();
            if (currentTrade.isOpened()) {
                Num currentPrice = priceIndicator.getValue(index);
                int tradeIndex = currentTrade.getEntry().getIndex();

                if (currentTrade.getEntry().isBuy()) {
                    satisfied = isBuySatisfied(currentPrice, index, tradeIndex);
                } else {
                    satisfied = isSellSatisfied(currentPrice, index, tradeIndex);
                }
            }
        }
        traceIsSatisfied(index, satisfied);
        return satisfied;
    }
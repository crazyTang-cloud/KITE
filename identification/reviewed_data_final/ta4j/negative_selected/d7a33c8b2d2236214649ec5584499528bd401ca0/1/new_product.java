    public List<Trade> run(int slicePosition) {
        List<Trade> trades = runner.run(slicePosition);
        List<Trade> tradesWithShortSells = new ArrayList<Trade>();

        for (int i = 0; i < (trades.size() - 1); i++) {

            Trade trade = trades.get(i);
            tradesWithShortSells.add(trade);

            Trade nextTrade = trades.get(i + 1);

            Trade shortSell = new Trade(OperationType.SELL);
            shortSell.operate(trade.getExit().getIndex());
            shortSell.operate(nextTrade.getEntry().getIndex());
            tradesWithShortSells.add(shortSell);
        }

        if (!trades.isEmpty()) {
            tradesWithShortSells.add(trades.get(trades.size() - 1));
        }

        return tradesWithShortSells;
    }
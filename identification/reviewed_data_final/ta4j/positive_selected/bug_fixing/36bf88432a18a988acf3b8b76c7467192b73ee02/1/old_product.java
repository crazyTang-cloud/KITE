    public double getTotalReturn() {

        Num totalProduct = numOf(1);
        int completeTimeframes = (getTimeSeries().getBarCount() / barCount);

        for (int i = 1; i <= completeTimeframes; i++) {
            int index = i * barCount;
            Num currentReturn = getValue(index);

            // Skip NaN at the end of a series
            if (currentReturn != NaN) {
                currentReturn = currentReturn.plus(ONE);
                totalProduct = totalProduct.multipliedBy(currentReturn);
            }
        }

        return (Math.pow(totalProduct.doubleValue(), (1.0 / completeTimeframes)));
    }
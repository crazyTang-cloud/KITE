    public Decision applyFor(TimeSeries otherSeries) {
        return new Decision(strategy, otherSeries, criterion);
    }
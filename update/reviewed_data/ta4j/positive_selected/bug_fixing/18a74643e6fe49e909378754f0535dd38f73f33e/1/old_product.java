    public Decision applyFor(int slicePosition) {
        List<Trade> newTrades = runner.run(slicePosition);
        return new Decision(strategy, slicer, slicerPosition+1, criterion, newTrades, runner);
    }
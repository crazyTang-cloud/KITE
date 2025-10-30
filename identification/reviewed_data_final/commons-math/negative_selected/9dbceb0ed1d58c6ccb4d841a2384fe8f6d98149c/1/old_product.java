    private int findBin(double value) {
        return AccurateMath.min(AccurateMath.max((int) AccurateMath.ceil((value - min) / delta) - 1, 0),
                                binCount - 1);
    }
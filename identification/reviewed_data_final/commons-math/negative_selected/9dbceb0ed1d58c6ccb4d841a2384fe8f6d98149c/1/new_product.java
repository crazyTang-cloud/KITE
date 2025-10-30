    private int findBin(double value) {
        return Math.min(Math.max((int) AccurateMath.ceil((value - min) / delta) - 1,
                                 0),
                        binCount - 1);
    }
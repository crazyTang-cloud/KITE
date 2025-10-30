    public double getSlopeStdErr() {
        return AccurateMath.sqrt(getMeanSquareError() / sumXX);
    }
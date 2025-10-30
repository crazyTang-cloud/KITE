    public double getSumSquaredErrors() {
        return AccurateMath.max(0d, sumYY - sumXY * sumXY / sumXX);
    }
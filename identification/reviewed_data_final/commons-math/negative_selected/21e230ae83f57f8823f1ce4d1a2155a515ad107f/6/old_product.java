    public double getSlope() {
        if (n < 2) {
            return Double.NaN; //not enough data
        }
        if (AccurateMath.abs(sumXX) < 10 * Double.MIN_VALUE) {
            return Double.NaN; //not enough variation in x
        }
        return sumXY / sumXX;
    }
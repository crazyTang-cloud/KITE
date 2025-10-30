    public double getSumSquaredErrors() {
        return JdkMath.max(0d, sumYY - sumXY * sumXY / sumXX);
    }
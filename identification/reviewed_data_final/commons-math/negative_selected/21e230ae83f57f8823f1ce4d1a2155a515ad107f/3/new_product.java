    public double getSlopeStdErr() {
        return JdkMath.sqrt(getMeanSquareError() / sumXX);
    }
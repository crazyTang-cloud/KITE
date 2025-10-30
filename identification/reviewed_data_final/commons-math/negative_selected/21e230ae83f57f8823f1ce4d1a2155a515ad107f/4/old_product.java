    public double getInterceptStdErr() {
        if( !hasIntercept ){
            return Double.NaN;
        }
        return AccurateMath.sqrt(
            getMeanSquareError() * ((1d / n) + (xbar * xbar) / sumXX));
    }
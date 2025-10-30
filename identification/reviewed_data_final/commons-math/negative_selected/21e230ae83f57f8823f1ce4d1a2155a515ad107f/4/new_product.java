    public double getInterceptStdErr() {
        if( !hasIntercept ){
            return Double.NaN;
        }
        return JdkMath.sqrt(
            getMeanSquareError() * ((1d / n) + (xbar * xbar) / sumXX));
    }
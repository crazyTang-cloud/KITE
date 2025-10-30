    public double getNumericalVariance() {
        final double p = getProbabilityOfSuccess();
        return getNumberOfTrials() * p * (1 - p);
    }
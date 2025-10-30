    public double getSignificance() {
        if (n < 3) {
            return Double.NaN;
        }
        // No advertised NotStrictlyPositiveException here - will return NaN above
        TDistribution distribution = TDistribution.of(n - 2d);
        return 2d * (1.0 - distribution.cumulativeProbability(
                    AccurateMath.abs(getSlope()) / getSlopeStdErr()));
    }
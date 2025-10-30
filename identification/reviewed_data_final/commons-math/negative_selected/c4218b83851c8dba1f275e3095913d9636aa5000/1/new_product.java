    public ConfidenceInterval createInterval(int numberOfTrials, int numberOfSuccesses, double confidenceLevel) {
        IntervalUtils.checkParameters(numberOfTrials, numberOfSuccesses, confidenceLevel);
        final double alpha = (1 - confidenceLevel) / 2;
        final NormalDistribution normalDistribution = new NormalDistribution(0, 1);
        final double z = normalDistribution.inverseCumulativeProbability(1 - alpha);
        final double zSquared = z * z;
        final double oneOverNumTrials = 1d / numberOfTrials;
        final double zSquaredOverNumTrials = zSquared * oneOverNumTrials;
        final double mean = oneOverNumTrials * numberOfSuccesses;

        final double factor = 1 / (1 + zSquaredOverNumTrials);
        final double modifiedSuccessRatio = mean + zSquaredOverNumTrials / 2;
        final double difference = z * FastMath.sqrt(oneOverNumTrials * mean * (1 - mean) +
                                                    (oneOverNumTrials * zSquaredOverNumTrials / 4));

        final double lowerBound = factor * (modifiedSuccessRatio - difference);
        final double upperBound = factor * (modifiedSuccessRatio + difference);
        return new ConfidenceInterval(lowerBound, upperBound, confidenceLevel);
    }
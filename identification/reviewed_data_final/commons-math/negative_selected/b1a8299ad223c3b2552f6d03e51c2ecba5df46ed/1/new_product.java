    public ContinuousDistribution.Sampler createSampler(final UniformRandomProvider rng) {
        if (!loaded) {
            throw new MathIllegalStateException(LocalizedFormats.DISTRIBUTION_NOT_LOADED);
        }
        return super.createSampler(rng);
    }
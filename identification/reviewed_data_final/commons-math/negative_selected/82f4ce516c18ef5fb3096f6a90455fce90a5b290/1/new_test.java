    public void testSampler() {
        final double value = 12.345;
        final RealDistribution.Sampler sampler = new ConstantRealDistribution(value).createSampler(null);
        for (int i = 0; i < 10; i++) {
            Assert.assertEquals(value, sampler.sample(), 0);
        }
    }
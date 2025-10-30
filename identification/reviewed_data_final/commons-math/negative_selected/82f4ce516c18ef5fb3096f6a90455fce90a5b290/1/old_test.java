    public void testSampler() {
        ConstantRealDistribution dist = new ConstantRealDistribution(0);
        for (int i = 0; i < 10; i++) {
            Assert.assertEquals(0, dist.sample(), 0);
        }
    }
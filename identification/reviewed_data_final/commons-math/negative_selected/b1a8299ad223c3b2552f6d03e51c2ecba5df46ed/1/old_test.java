    public void testNextFail1() {
        try {
            empiricalDistribution.createSampler(RandomSource.create(RandomSource.JDK)).sample();
            Assert.fail("Expecting MathIllegalStateException");
        } catch (MathIllegalStateException ex) {
            // expected
        }
    }
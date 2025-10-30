    public void testNaN() {
        Skewness skew = new Skewness();
        Assert.assertTrue(Double.isNaN(skew.getResult()));
        skew.increment(1d);
        Assert.assertTrue(Double.isNaN(skew.getResult()));
        skew.increment(1d);
        Assert.assertTrue(Double.isNaN(skew.getResult()));
        skew.increment(1d);
        Assert.assertFalse(Double.isNaN(skew.getResult()));
    }
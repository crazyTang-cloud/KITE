    public void testSomeValues() {
        final UnivariateRealFunction f = new Gaussian();

        Assert.assertEquals(0, f.value(Double.NEGATIVE_INFINITY), 0);
        Assert.assertEquals(1 / FastMath.sqrt(2 * Math.PI), f.value(0), EPS);
        Assert.assertEquals(0, f.value(Double.POSITIVE_INFINITY), 0);
    }
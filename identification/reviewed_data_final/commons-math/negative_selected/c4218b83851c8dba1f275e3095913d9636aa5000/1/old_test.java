    public void testMath1421() {
        double lo = new WilsonScoreInterval().createInterval(19436, 0, 0.95).getLowerBound();
        Assert.assertTrue(lo + " < 0", lo >= 0);
    }
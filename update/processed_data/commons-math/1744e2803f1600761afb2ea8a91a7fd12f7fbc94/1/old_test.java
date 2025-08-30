    public void testAllTechniquesPercentileUsingMedianOf3Pivoting() {
        pivotingStrategy = Percentile.PivotingStrategy.MEDIAN_OF_3;
        Assert.assertEquals(Percentile.PivotingStrategy.MEDIAN_OF_3,
                            ((Percentile) getUnivariateStatistic()).getPivotingStrategy());
        checkAllTechniquesPercentile();
    }
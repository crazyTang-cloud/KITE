    public void betterThan() {
        AnalysisCriterion criterion = new VersusBuyAndHoldCriterion(new TotalProfitCriterion());
        assertTrue(criterion.betterThan(2.0, 1.5));
        assertFalse(criterion.betterThan(1.5, 2.0));
    }
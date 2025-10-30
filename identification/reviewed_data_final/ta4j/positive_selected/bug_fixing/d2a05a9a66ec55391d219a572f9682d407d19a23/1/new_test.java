    public void betterThan() {
        AnalysisCriterion criterion = getCriterion();
        assertTrue(criterion.betterThan(numOf(8), numOf(12)));
        assertFalse(criterion.betterThan(numOf(12), numOf(8)));
    }
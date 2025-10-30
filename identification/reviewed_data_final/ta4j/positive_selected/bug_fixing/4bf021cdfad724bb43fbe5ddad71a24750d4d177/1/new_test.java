    public void betterThan() {
        AnalysisCriterion criterion = getCriterion();
        assertTrue(criterion.betterThan(numOf(6), numOf(3)));
        assertFalse(criterion.betterThan(numOf(4), numOf(7)));
    }
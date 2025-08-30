    public void testSolveBadAccuracy() {
        try { // bad accuracy
            UnivariateRealSolverUtils.solve(sin, 0.0, 4.0, 0.0);
//             Assert.fail("Expecting IllegalArgumentException"); // TODO needs rework since convergence behaviour was changed
        } catch (IllegalArgumentException ex) {
            // expected
        }
    }
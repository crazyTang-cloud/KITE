    public static double solve(UnivariateRealFunction function,
                               double x0, double x1,
                               double absoluteAccuracy) {
        if (function == null) {
            throw new NullArgumentException(LocalizedFormats.FUNCTION);
        }
        final UnivariateRealSolver solver = new BrentSolver(absoluteAccuracy);
        solver.setMaxEvaluations(Integer.MAX_VALUE);
        return solver.solve(function, x0, x1);
    }
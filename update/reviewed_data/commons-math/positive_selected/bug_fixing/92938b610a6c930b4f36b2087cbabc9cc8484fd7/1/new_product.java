    public double solve(int maxEval, final DifferentiableUnivariateRealFunction f,
                        final double min, final double max) {
        return super.solve(maxEval, f, UnivariateRealSolverUtils.midpoint(min, max));
    }
    public double solve(final DifferentiableUnivariateRealFunction f,
                        final double min, final double max) {
        return super.solve(f, UnivariateRealSolverUtils.midpoint(min, max));
    }
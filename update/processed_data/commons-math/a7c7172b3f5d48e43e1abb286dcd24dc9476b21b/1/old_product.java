    public double solve(int maxEval, UnivariateRealFunction f, double min,
                        double max, double startValue,
                        AllowedSolutions allowedSolutions) {
        this.allowed = allowedSolutions;
        return super.solve(maxEval, f, min, max, startValue);
    }
    public double solve(int maxEval, UnivariateRealFunction f, double min,
                        double max, double startValue,
                        AllowedSolution allowedSolution) {
        this.allowed = allowedSolution;
        return super.solve(maxEval, f, min, max, startValue);
    }
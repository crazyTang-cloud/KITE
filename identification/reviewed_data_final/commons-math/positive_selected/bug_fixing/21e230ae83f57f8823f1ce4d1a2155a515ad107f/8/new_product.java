    public SparseGradient sqrt() {
        final double sqrt = JdkMath.sqrt(value);
        return new SparseGradient(sqrt, 0.5 / sqrt, derivatives);
    }
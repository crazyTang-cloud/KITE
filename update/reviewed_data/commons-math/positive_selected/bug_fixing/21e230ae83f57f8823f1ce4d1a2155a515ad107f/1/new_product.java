    public SparseGradient exp() {
        final double e = JdkMath.exp(value);
        return new SparseGradient(e, e, derivatives);
    }
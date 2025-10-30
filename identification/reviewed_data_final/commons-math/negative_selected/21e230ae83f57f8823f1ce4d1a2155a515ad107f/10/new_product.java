    public SparseGradient sin() {
        return new SparseGradient(JdkMath.sin(value), JdkMath.cos(value), derivatives);
    }
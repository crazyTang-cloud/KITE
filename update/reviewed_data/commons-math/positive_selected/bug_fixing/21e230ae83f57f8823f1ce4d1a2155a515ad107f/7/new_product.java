    public SparseGradient toRadians() {
        return new SparseGradient(JdkMath.toRadians(value), JdkMath.toRadians(1.0), derivatives);
    }
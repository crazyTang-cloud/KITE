    public SparseGradient cos() {
        return new SparseGradient(JdkMath.cos(value), -JdkMath.sin(value), derivatives);
    }
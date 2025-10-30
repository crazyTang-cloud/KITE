    public SparseGradient cosh() {
        return new SparseGradient(JdkMath.cosh(value), JdkMath.sinh(value), derivatives);
    }
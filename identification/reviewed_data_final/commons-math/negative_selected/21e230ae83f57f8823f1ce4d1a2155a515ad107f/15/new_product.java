    public SparseGradient signum() {
        return createConstant(JdkMath.signum(value));
    }
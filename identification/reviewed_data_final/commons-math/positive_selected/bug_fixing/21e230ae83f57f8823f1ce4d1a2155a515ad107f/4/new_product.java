    public SparseGradient log() {
        return new SparseGradient(JdkMath.log(value), 1.0 / value, derivatives);
    }
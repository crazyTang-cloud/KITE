    public SparseGradient signum() {
        return createConstant(AccurateMath.signum(value));
    }
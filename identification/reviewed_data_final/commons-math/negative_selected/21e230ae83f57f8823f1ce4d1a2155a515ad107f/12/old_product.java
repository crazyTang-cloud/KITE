    public SparseGradient cosh() {
        return new SparseGradient(AccurateMath.cosh(value), AccurateMath.sinh(value), derivatives);
    }
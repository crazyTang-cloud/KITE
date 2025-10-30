    public SparseGradient exp() {
        final double e = AccurateMath.exp(value);
        return new SparseGradient(e, e, derivatives);
    }
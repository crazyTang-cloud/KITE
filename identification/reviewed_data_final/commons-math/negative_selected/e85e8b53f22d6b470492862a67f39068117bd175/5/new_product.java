    public SparseGradient tanh() {
        final double t = AccurateMath.tanh(value);
        return new SparseGradient(t, 1 - t * t, derivatives);
    }
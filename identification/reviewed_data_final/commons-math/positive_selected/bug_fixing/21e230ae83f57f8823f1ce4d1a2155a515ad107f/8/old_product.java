    public SparseGradient sqrt() {
        final double sqrt = AccurateMath.sqrt(value);
        return new SparseGradient(sqrt, 0.5 / sqrt, derivatives);
    }
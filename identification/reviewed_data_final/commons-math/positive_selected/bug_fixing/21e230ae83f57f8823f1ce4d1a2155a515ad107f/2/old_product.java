    public SparseGradient sin() {
        return new SparseGradient(AccurateMath.sin(value), AccurateMath.cos(value), derivatives);
    }
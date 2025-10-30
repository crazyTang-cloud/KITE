    public SparseGradient cos() {
        return new SparseGradient(AccurateMath.cos(value), -AccurateMath.sin(value), derivatives);
    }
    public SparseGradient log() {
        return new SparseGradient(AccurateMath.log(value), 1.0 / value, derivatives);
    }
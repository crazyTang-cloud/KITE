    public SparseGradient cbrt() {
        final double cbrt = AccurateMath.cbrt(value);
        return new SparseGradient(cbrt, 1.0 / (3 * cbrt * cbrt), derivatives);
    }
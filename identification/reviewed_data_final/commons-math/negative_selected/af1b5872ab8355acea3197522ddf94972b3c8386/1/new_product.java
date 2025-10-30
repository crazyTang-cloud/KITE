    public double getNumericalVariance() {
        double n = upperMinusLower + 1;
        return (n * n - 1) / 12.0;
    }
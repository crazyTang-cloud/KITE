    public double value(double x) {
        final double diff = x - mean;
        return norm * FastMath.exp(-diff * diff * i2s2);
    }
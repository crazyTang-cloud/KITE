    public double cumulativeProbability(double x) {
        double ret;

        if (x <= 0) {
            ret = 0;
        } else {
            ret = RegularizedGamma.P.value(shape, x / scale);
        }

        return ret;
    }
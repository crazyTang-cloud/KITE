    public PolynomialSplineFunction interpolate(double x[], double y[]) {
        if (x.length != y.length) {
            throw MathRuntimeException.createIllegalArgumentException(
                  LocalizedFormats.DIMENSIONS_MISMATCH_SIMPLE, x.length, y.length);
        }

        if (x.length < 2) {
            throw MathRuntimeException.createIllegalArgumentException(
                  LocalizedFormats.WRONG_NUMBER_OF_POINTS, 2, x.length);
        }

        // Number of intervals.  The number of data points is n + 1.
        int n = x.length - 1;

        for (int i = 0; i < n; i++) {
            if (x[i] >= x[i + 1]) {
                throw MathRuntimeException.createIllegalArgumentException(
                LocalizedFormats.NOT_STRICTLY_INCREASING_NUMBER_OF_POINTS,
                i, i+1, x[i], x[i+1]);
            }
        }

        // Slope of the lines between the datapoints.
        final double m[] = new double[n];
        for (int i = 0; i < n; i++) {
            m[i] = (y[i + 1] - y[i]) / (x[i + 1] - x[i]);
        }

        PolynomialFunction polynomials[] = new PolynomialFunction[n];
        final double coefficients[] = new double[2];
        for (int i = 0; i < n; i++) {
            coefficients[0] = y[i];
            coefficients[1] = m[i];
            polynomials[i] = new PolynomialFunction(coefficients);
        }

        return new PolynomialSplineFunction(x, polynomials);
    }
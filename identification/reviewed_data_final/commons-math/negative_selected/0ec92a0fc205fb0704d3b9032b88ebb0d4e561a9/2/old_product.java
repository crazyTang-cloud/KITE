    public Complex exp() {
        if (isNaN()) {
            return Complex.NaN;
        }

        double expReal = Math.exp(real);
        return createComplex(expReal *  Math.cos(imaginary), expReal * Math.sin(imaginary));
    }
    public static UnivariateFunction combine(final BivariateRealFunction combiner,
                                                 final UnivariateFunction f,
                                                 final UnivariateFunction g) {
        return new UnivariateFunction() {
            /** {@inheritDoc} */
            public double value(double x) {
                return combiner.value(f.value(x), g.value(x));
            }
        };
    }
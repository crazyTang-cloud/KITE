    public static UnivariateRealFunction combine(final BivariateRealFunction combiner,
                                                 final UnivariateRealFunction f,
                                                 final UnivariateRealFunction g) {
        return new UnivariateRealFunction() {
            /** {@inheritDoc} */
            public double value(double x) {
                return combiner.value(f.value(x), g.value(x));
            }
        };
    }
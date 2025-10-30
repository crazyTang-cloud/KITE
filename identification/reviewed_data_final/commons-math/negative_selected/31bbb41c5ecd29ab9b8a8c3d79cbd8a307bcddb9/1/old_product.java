    public double[] transform(UnivariateFunction f,
        double min, double max, int n) throws
        NonMonotonicSequenceException,
        NotStrictlyPositiveException,
        MathIllegalArgumentException {

        final double[] data = FunctionUtils.sample(f, min, max, n);
        data[0] = 0.0;
        if (orthogonal) {
            final double s = FastMath.sqrt(2.0 / n);
            return FastFourierTransformer.scaleArray(fst(data), s);
        }
        return fst(data);
    }
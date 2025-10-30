    public final double[] smooth(final double[] xval, final double[] yval)
            throws MathException {

        final double[] unitWeights = new double[xval.length];
        Arrays.fill(unitWeights, 1.0);

        return smooth(xval, yval, unitWeights);

    }
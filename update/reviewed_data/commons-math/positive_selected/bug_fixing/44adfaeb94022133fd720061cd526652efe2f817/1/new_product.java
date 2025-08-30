    public double[] fit() {
        return fit(new Gaussian.Parametric(),
                   (new ParameterGuesser(getObservations())).guess());
    }
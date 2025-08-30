    public double[] fit() {
        return fit((new ParameterGuesser(getObservations())).guess());
    }
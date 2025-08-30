    public HarmonicFunction fit() throws OptimizationException {
        // shall we compute the first guess of the parameters ourselves ?
        if (parameters == null) {
            final WeightedObservedPoint[] observations = fitter.getObservations();
            if (observations.length < 4) {
                throw new NumberIsTooSmallException(LocalizedFormats.INSUFFICIENT_OBSERVED_POINTS_IN_SAMPLE,
                                                    observations.length, 4, true);
            }

            HarmonicCoefficientsGuesser guesser = new HarmonicCoefficientsGuesser(observations);
            guesser.guess();
            parameters = new double[] {
                guesser.getGuessedAmplitude(),
                guesser.getGuessedPulsation(),
                guesser.getGuessedPhase()
            };
        }

        double[] fitted = fitter.fit(new ParametricHarmonicFunction(), parameters);
        return new HarmonicFunction(fitted[0], fitted[1], fitted[2]);
    }
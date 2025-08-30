    public void testFit04()
    throws OptimizationException {
        GaussianFitter fitter = new GaussianFitter(new LevenbergMarquardtOptimizer());
        addDatasetToGaussianFitter(DATASET2, fitter);
        GaussianFunction fitFunction = fitter.fit();
        assertEquals(-256534.689445631, fitFunction.getA(), 1e-4);
        assertEquals(481328.2181530679, fitFunction.getB(), 1e-4);
        assertEquals(-10.5217226891099, fitFunction.getC(), 1e-4);
        assertEquals(-7.64248239366800, fitFunction.getD(), 1e-4);
    }
    public void testFit04()
    throws OptimizationException 
    {
        GaussianFitter fitter = new GaussianFitter(new LevenbergMarquardtOptimizer());
        addDatasetToGaussianFitter(DATASET2, fitter);
        double[] parameters = fitter.fit();

        assertEquals(233003.2967252038, parameters[0], 1e-4);
        assertEquals(-10.654887521095983, parameters[1], 1e-4);
        assertEquals(4.335937353196641, parameters[2], 1e-4);
    }  
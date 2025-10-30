    private void testInterpolation( double minimumX, double maximumX, double minimumY, double maximumY,
                                    int numberOfElements, int numberOfSamples, BivariateFunction f, double tolerance,
                                    double maxTolerance )
    {
        double expected;
        double actual;
        double currentX;
        double currentY;
        final double deltaX = ( maximumX - minimumX ) / ( (double) numberOfElements );
        final double deltaY = ( maximumY - minimumY ) / ( (double) numberOfElements );
        double xValues[] = new double[numberOfElements];
        double yValues[] = new double[numberOfElements];
        double zValues[][] = new double[numberOfElements][numberOfElements];

        for ( int i = 0; i < numberOfElements; i++ )
        {
            xValues[i] = minimumX + deltaX * (double) i;
            for ( int j = 0; j < numberOfElements; j++ )
            {
                yValues[j] = minimumY + deltaY * (double) j;
                zValues[i][j] = f.value( xValues[i], yValues[j] );
            }
        }

        BivariateFunction interpolation = new PiecewiseBicubicSplineInterpolatingFunction( xValues, yValues, zValues );

        for ( int i = 0; i < numberOfElements; i++ )
        {
            currentX = xValues[i];
            for ( int j = 0; j < numberOfElements; j++ )
            {
                currentY = yValues[j];
                expected = f.value( currentX, currentY );
                actual = interpolation.value( currentX, currentY );
                assertTrue( Precision.equals( expected, actual ) );
            }
        }

        final RandomGenerator rng = new Well19937c( 1234567L ); // "tol" depends on the seed.
        final UniformRealDistribution distX =
            new UniformRealDistribution( rng, xValues[0], xValues[xValues.length - 1] );
        final UniformRealDistribution distY =
            new UniformRealDistribution( rng, yValues[0], yValues[yValues.length - 1] );

        double sumError = 0;
        for ( int i = 0; i < numberOfSamples; i++ )
        {
            currentX = distX.sample();
            currentY = distY.sample();
            expected = f.value( currentX, currentY );
            actual = interpolation.value( currentX, currentY );
            sumError += FastMath.abs( actual - expected );
            assertEquals( expected, actual, maxTolerance );
    }

        assertEquals( 0.0, ( sumError / (double) numberOfSamples ), tolerance );
    }
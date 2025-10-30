    private static void doTestTransformComplex(final int n, final double tol,
        final boolean forward, final boolean standard) {
        final FastFourierTransformer fft;
        if (standard) {
            fft = FastFourierTransformer.create();
        } else {
            fft = FastFourierTransformer.createUnitary();
        }
        final Complex[] x = createComplexData(n);
        final Complex[] expected;
        final Complex[] actual;
        final double s;
        if (forward) {
            expected = dft(x, -1);
            s = standard ? 1.0 : 1.0 / FastMath.sqrt(n);
            actual = fft.transform(x);
        } else {
            expected = dft(x, 1);
            s = standard ? 1.0 / n : 1.0 / FastMath.sqrt(n);
            actual = fft.inverseTransform(x);
        }
        for (int i = 0; i < n; i++) {
            final String msg = String.format("%d, %d", n, i);
            final double re = s * expected[i].getReal();
            Assert.assertEquals(msg, re, actual[i].getReal(),
                tol * FastMath.abs(re));
            final double im = s * expected[i].getImaginary();
            Assert.assertEquals(msg, im, actual[i].getImaginary(), tol *
                FastMath.abs(re));
        }
    }
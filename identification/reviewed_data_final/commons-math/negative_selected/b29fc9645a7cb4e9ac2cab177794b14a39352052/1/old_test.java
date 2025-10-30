    public void testScalarMultiplyNaN() {
        Complex x = new Complex(3.0, 4.0);
        Complex z = x.multiply(Double.NaN);
        Assert.assertTrue(z.isNaN());
    }
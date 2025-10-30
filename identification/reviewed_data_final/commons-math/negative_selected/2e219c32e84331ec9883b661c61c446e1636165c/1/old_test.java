    public void testPlusMinus() {
        BlockFieldMatrix<Fraction> m = new BlockFieldMatrix<>(testData);
        BlockFieldMatrix<Fraction> m2 = new BlockFieldMatrix<>(testDataInv);
        TestUtils.assertEquals(m.subtract(m2), m2.scalarMultiply(new Fraction(-1)).add(m));
        try {
            m.subtract(new BlockFieldMatrix<>(testData2));
            Assert.fail("Expecting illegalArgumentException");
        } catch (MathIllegalArgumentException ex) {
            // ignored
        }
    }
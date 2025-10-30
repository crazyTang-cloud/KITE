    public void testPlusMinus() {
        BlockFieldMatrix<Dfp> m = new BlockFieldMatrix<>(testData);
        BlockFieldMatrix<Dfp> m2 = new BlockFieldMatrix<>(testDataInv);
        TestUtils.assertEquals(m.subtract(m2), m2.scalarMultiply(Dfp25.of(-1)).add(m));
        try {
            m.subtract(new BlockFieldMatrix<>(testData2));
            Assert.fail("Expecting illegalArgumentException");
        } catch (MathIllegalArgumentException ex) {
            // ignored
        }
    }
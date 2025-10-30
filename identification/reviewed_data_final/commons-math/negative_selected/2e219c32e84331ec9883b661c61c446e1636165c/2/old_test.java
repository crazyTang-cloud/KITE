    public void testAddFail() {
        BlockFieldMatrix<Fraction> m = new BlockFieldMatrix<>(testData);
        BlockFieldMatrix<Fraction> m2 = new BlockFieldMatrix<>(testData2);
        try {
            m.add(m2);
            Assert.fail("MathIllegalArgumentException expected");
        } catch (MathIllegalArgumentException ex) {
            // ignored
        }
    }
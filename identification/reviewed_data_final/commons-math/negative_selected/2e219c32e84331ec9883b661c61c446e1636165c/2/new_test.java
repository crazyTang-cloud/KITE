    public void testAddFail() {
        BlockFieldMatrix<Dfp> m = new BlockFieldMatrix<>(testData);
        BlockFieldMatrix<Dfp> m2 = new BlockFieldMatrix<>(testData2);
        try {
            m.add(m2);
            Assert.fail("MathIllegalArgumentException expected");
        } catch (MathIllegalArgumentException ex) {
            // ignored
        }
    }
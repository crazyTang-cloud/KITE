    public void testTranspose() {
        FieldMatrix<Fraction> m = new BlockFieldMatrix<>(testData);
        FieldMatrix<Fraction> mIT = new FieldLUDecomposition<>(m).getSolver().getInverse().transpose();
        FieldMatrix<Fraction> mTI = new FieldLUDecomposition<>(m.transpose()).getSolver().getInverse();
        TestUtils.assertEquals(mIT, mTI);
        m = new BlockFieldMatrix<>(testData2);
        FieldMatrix<Fraction> mt = new BlockFieldMatrix<>(testData2T);
        TestUtils.assertEquals(mt, m.transpose());
    }
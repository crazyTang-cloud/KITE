    public void testAdd() {
        BlockFieldMatrix<Fraction> m = new BlockFieldMatrix<>(testData);
        BlockFieldMatrix<Fraction> mInv = new BlockFieldMatrix<>(testDataInv);
        FieldMatrix<Fraction> mPlusMInv = m.add(mInv);
        Fraction[][] sumEntries = mPlusMInv.getData();
        for (int row = 0; row < m.getRowDimension(); row++) {
            for (int col = 0; col < m.getColumnDimension(); col++) {
                Assert.assertEquals(testDataPlusInv[row][col],sumEntries[row][col]);
            }
        }
    }
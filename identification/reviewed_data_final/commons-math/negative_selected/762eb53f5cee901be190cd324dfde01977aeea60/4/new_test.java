    public void testGetRowMatrix() {
        FieldMatrix<Fraction> m     = new BlockFieldMatrix<>(subTestData);
        FieldMatrix<Fraction> mRow0 = new BlockFieldMatrix<>(subRow0);
        FieldMatrix<Fraction> mRow3 = new BlockFieldMatrix<>(subRow3);
        Assert.assertEquals("Row0", mRow0, m.getRowMatrix(0));
        Assert.assertEquals("Row3", mRow3, m.getRowMatrix(3));
        try {
            m.getRowMatrix(-1);
            Assert.fail("Expecting OutOfRangeException");
        } catch (OutOfRangeException ex) {
            // expected
        }
        try {
            m.getRowMatrix(4);
            Assert.fail("Expecting OutOfRangeException");
        } catch (OutOfRangeException ex) {
            // expected
        }
    }
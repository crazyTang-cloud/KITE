    public void testGetRowVector() {
        FieldMatrix<Fraction> m = new BlockFieldMatrix<>(subTestData);
        FieldVector<Fraction> mRow0 = new ArrayFieldVector<>(subRow0[0]);
        FieldVector<Fraction> mRow3 = new ArrayFieldVector<>(subRow3[0]);
        Assert.assertEquals(mRow0, m.getRowVector(0));
        Assert.assertEquals(mRow3, m.getRowVector(3));
        try {
            m.getRowVector(-1);
            Assert.fail("Expecting OutOfRangeException");
        } catch (OutOfRangeException ex) {
            // expected
        }
        try {
            m.getRowVector(4);
            Assert.fail("Expecting OutOfRangeException");
        } catch (OutOfRangeException ex) {
            // expected
        }
    }
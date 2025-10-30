    public void setRowVector(final int row, final RealVector vector)
        throws MatrixIndexException, InvalidMatrixException {
        try {
            setRow(row, ((ArrayRealVector) vector).getDataRef());
        } catch (ClassCastException cce) {
            super.setRowVector(row, vector);
        }
    }
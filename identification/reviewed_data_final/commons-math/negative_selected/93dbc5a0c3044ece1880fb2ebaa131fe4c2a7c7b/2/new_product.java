    public double getEntry(final int row, final int column)
        throws MatrixIndexException {
        try {
            return data[row][column];
        } catch (ArrayIndexOutOfBoundsException e) {
            throw new MatrixIndexException(
                      NO_ENTRY_MESSAGE, row, column, getRowDimension(), getColumnDimension());
        }
    }
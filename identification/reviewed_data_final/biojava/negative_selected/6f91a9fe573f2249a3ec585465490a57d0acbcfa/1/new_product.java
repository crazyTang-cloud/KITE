    public short getValue(C from, C to) {
        int row = getIndexOfCompound(rows, from), col = getIndexOfCompound(cols, to);
        if (row == -1 || col == -1) {
            row = getIndexOfCompound(cols, from);
            col = getIndexOfCompound(rows, to);
            if (row == -1 || col == -1) {
                return min;
            }
        }
        return matrix[row][col];
    }
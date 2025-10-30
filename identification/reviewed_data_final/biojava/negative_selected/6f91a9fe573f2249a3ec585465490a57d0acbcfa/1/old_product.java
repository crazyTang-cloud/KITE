    public short getValue(C from, C to) {
        int row = rows.indexOf(from), col = cols.indexOf(to);
        if (row == -1 || col == -1) {
            row = cols.indexOf(from);
            col = rows.indexOf(to);
            if (row == -1 || col == -1) {
                return min;
            }
        }
        return matrix[row][col];
    }
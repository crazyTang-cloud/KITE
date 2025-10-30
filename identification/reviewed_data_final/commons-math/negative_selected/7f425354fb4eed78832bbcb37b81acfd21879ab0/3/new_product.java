    public double getDiagonalOfHatMatrix(double[] rowData) {
        double[] wk = new double[this.nvars];
        int pos;
        double total;

        if (rowData.length > nvars) {
            return Double.NaN;
        }
        double[] xrow;
        if (this.hasIntercept) {
            xrow = new double[rowData.length + 1];
            xrow[0] = 1.0;
            System.arraycopy(rowData, 0, xrow, 1, rowData.length);
        } else {
            xrow = rowData;
        }
        double hii = 0.0;
        for (int col = 0; col < xrow.length; col++) {
            if (AccurateMath.sqrt(d[col]) < tol[col]) {
                wk[col] = 0.0;
            } else {
                pos = col - 1;
                total = xrow[col];
                for (int row = 0; row < col; row++) {
                    total = smartAdd(total, -wk[row] * r[pos]);
                    pos += nvars - row - 2;
                }
                wk[col] = total;
                hii = smartAdd(hii, (total * total) / d[col]);
            }
        }
        return hii;
    }
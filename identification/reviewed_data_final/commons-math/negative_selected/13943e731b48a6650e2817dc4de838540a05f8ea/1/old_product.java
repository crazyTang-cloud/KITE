    public RealMatrix getQT() {
        if (cachedQT == null) {

            // QT is supposed to be m x m
            final int n = qr[0].length;
            final int m = qr.length;
            cachedQT = MatrixUtils.createRealMatrix(m, m);

            /*
             * Q = Q1 Q2 ... Q_m, so Q is formed by first constructing Q_m and then
             * applying the Householder transformations Q_(m-1),Q_(m-2),...,Q1 in
             * succession to the result
             */
            for (int minor = m - 1; minor >= rank; minor--) {
                cachedQT.setEntry(minor, minor, 1.0);
            }

            for (int minor = rank - 1; minor >= 0; minor--) {
                //final double[] qrtMinor = qrt[minor];
                final int p_minor = permutation[minor];
                cachedQT.setEntry(minor, minor, 1.0);
                //if (qrtMinor[minor] != 0.0) {
                for (int col = minor; col < m; col++) {
                    double alpha = 0.0;
                    for (int row = minor; row < m; row++) {
                        alpha -= cachedQT.getEntry(col, row) * qr[row][p_minor];
                    }
                    alpha /= rDiag[p_minor] * qr[minor][p_minor];
                    for (int row = minor; row < m; row++) {
                        cachedQT.addToEntry(col, row, -alpha * qr[row][p_minor]);
                    }
                }
                //}
            }
        }
        // return the cached matrix
        return cachedQT;
    }
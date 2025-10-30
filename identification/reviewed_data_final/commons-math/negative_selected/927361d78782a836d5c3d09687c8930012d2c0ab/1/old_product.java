        public RealMatrix getInverse() {
            return solve(MatrixUtils.createRealIdentityMatrix(rDiag.length));
        }
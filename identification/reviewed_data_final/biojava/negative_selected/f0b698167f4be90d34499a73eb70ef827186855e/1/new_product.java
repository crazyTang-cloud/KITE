    public static Cut[] getCuts(int k, Subproblem subproblem, int[] dim, boolean anchor0) {
        Cut[] cuts;
        int m = subproblem.getQueryEndIndex() - subproblem.getQueryStartIndex() - (anchor0 ? 1 : 0);
        if (k < m) {
            cuts = new Cut[k];
            int firstCutIndex = subproblem.getQueryStartIndex() + (anchor0 ? 1 : 0);
            for (int i = 0; i < k; i++) {            	
            	cuts[i] = new Cut(firstCutIndex + i * (m - 1) / (k - 1), dim);
            }
        } else {
            cuts = new Cut[m];
            for (int i = 0, x = subproblem.getQueryStartIndex() + (anchor0 ? 1 : 0); i < m; i++, x++) {
                cuts[i] = new Cut(x, dim);
            }
        }
        return cuts;
    }
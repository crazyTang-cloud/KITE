    public long apply(final byte[] buffer, final int seed) {
        if (seed == 0) {
            last = 0;
        }
        // Effectively:
        // result = Arrays.deepHashCode(new Object[] { last, buffer });
        // The method loops over items starting with result=1
        // for i in items:
        //    result = 31 * result + hashCode(i)
        // Here we unroll the computation to 2 iterations.
        // The computation is done using 32-bit integers then cast to a long
        final long result = 31 * (31 + Long.hashCode(last)) + Arrays.hashCode(buffer);
        last += result;
        return result;
    }
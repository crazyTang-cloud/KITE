    public long apply(final byte[] buffer, final int seed) {
        if (seed == 0) {
            last = 0;
        }
        final long result = Arrays.deepHashCode(new Object[] { last, buffer });
        last += result;
        return result;
    }
    public long[] getBits() {
        if (hasher.size() == 0) {
            return EMPTY;
        }

        // Note: This can be simplified if the StaticHasher exposed a getMaxIndex()
        // method. Since it maintains an ordered list of unique indices the maximum
        // is the last value in the iterator. Knowing this value would allow
        // exact allocation of the long[].
        // For now we assume that the long[] will have a positive length and at least
        // 1 bit set in the entire array.

        final int n = (int) Math.ceil(hasher.getShape().getNumberOfBits() * (1.0 / Long.SIZE));
        final long[] result = new long[n];
        final OfInt iter = hasher.iterator(hasher.getShape());
        iter.forEachRemaining((IntConsumer) idx -> {
            BloomFilterIndexer.checkPositive(idx);
            final int buffIdx = BloomFilterIndexer.getLongIndex(idx);
            final long buffOffset = BloomFilterIndexer.getLongBit(idx);
            result[buffIdx] |= buffOffset;
        });

        int limit = result.length;

        // Assume the array has a non-zero length and at least 1 bit set.
        // This is tested using assertions.
        assert limit > 0 : "Number of bits in Shape is 0";
        while (result[limit - 1] == 0) {
            limit--;
            // If the hasher was not empty it is not possible to return
            // an array of length zero.
            assert limit > 0 : "Hasher reported a non-zero size but has no indices";
        }
        if (limit < result.length) {
            return Arrays.copyOf(result, limit);
        }
        return result;
    }
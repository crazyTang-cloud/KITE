    public void mergeTest_Overflow() {
        final Hasher hasher = new FixedIndexesTestHasher(shape, 1, 2, 3);
        final ArrayCountingBloomFilter bf = createFilter(hasher, shape);

        ArrayCountingBloomFilter bf2 = createFromCounts(new int[] {0, 0, Integer.MAX_VALUE});

        // Small + 1 = OK
        // should not fail as the counts are ignored
        assertTrue(bf.merge(bf2));
        assertTrue(bf.isValid());
        assertCounts(bf, new int[] {0, 1, 2, 1});

        // Big + 1 = Overflow
        assertTrue(bf2.isValid());
        assertFalse(bf2.merge(bf));
        assertFalse("Merge should overflow and the filter is invalid", bf2.isValid());

        // The counts are not clipped to max. They have simply overflowed.
        // Note that this is a merge and the count is only incremented by 1
        // and not the actual count at each index. So it is not 2 + Integer.MAX_VALUE.
        assertCounts(bf2, new int[] {0, 1, 1 + Integer.MAX_VALUE, 1});
    }
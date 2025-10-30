    public void removeTest_Counts_CountingBloomFilter() {
        assertRemove(counts -> createFilter(new FixedIndexesTestHasher(shape, counts), shape),
                CountingBloomFilter::remove);
    }
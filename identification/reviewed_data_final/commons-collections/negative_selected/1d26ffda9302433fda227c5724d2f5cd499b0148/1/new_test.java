    public void andCardinalityTest_CountingBloomFilter() {
        Hasher hasher = new StaticHasher( Arrays.asList( 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 ).iterator(), shape );

        CountingBloomFilter bf = createFilter(hasher, shape);

        Hasher hasher2 = new StaticHasher( Arrays.asList( 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 ).iterator(), shape );
        CountingBloomFilter bf2 = createFilter(hasher2, shape);

        assertEquals( 10, bf.andCardinality(bf2));
        assertEquals( 10, bf2.andCardinality(bf));

        hasher2 = new StaticHasher( Arrays.asList( 1, 2, 3, 4, 5 ).iterator(), shape );
        bf2 = createFilter(hasher2, shape);

        assertEquals( 5, bf.andCardinality(bf2));
        assertEquals( 5, bf2.andCardinality(bf));

        hasher2 = new StaticHasher( Arrays.asList( 11, 12, 13, 14, 15 ).iterator(), shape );
        bf2 = createFilter(hasher2, shape);
        assertEquals( 0, bf.andCardinality(bf2));
        assertEquals( 0, bf2.andCardinality(bf));


    }
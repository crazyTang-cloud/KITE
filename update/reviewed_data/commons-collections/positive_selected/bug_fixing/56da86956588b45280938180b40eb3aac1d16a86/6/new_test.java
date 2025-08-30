    public void testNoCleanup() {
        Consumer<Deque<BloomFilter>> underTest = LayerManager.Cleanup.noCleanup();
        Deque<BloomFilter> list = new LinkedList<>();
        for (int i = 0; i < 20; i++) {
            assertEquals(i, list.size());
            list.add(new SimpleBloomFilter(shape));
            underTest.accept(list);
        }
    }
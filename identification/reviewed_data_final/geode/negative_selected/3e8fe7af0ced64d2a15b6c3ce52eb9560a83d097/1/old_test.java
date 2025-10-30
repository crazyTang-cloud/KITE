  public void initializeWithNoLocalMemoryThrowsException() {
    expectedExceptions.expect(IllegalStateException.class);
    expectedExceptions.expectMessage("The data region to create lucene index should be with storage");
    boolean withPersistence = false;
    String name = "indexName";
    String regionPath = "regionName";
    Cache cache = Fakes.cache();
    initializeScenario(withPersistence, regionPath, cache, 0);
    LuceneIndexForPartitionedRegion index = new LuceneIndexForPartitionedRegion(name, regionPath, cache);
    index.initialize();
  }
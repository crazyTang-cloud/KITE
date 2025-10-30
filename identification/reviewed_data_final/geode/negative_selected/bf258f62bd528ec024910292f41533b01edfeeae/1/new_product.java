  public void initialize() {
    if (!hasInitialized) {
      /* create index region */
      PartitionedRegion dataRegion = (PartitionedRegion) cache.getRegion(regionPath);
      //assert dataRegion != null;
      RegionAttributes ra = dataRegion.getAttributes();
      DataPolicy dp = ra.getDataPolicy();
      final boolean withPersistence = dp.withPersistence();
      final boolean withStorage = ra.getPartitionAttributes().getLocalMaxMemory()>0;
      RegionShortcut regionShortCut;
      if (withPersistence) {
        // TODO: add PartitionedRegionAttributes instead
        regionShortCut = RegionShortcut.PARTITION_PERSISTENT;
      } else {
        regionShortCut = RegionShortcut.PARTITION;
      }

      // final boolean isOffHeap = ra.getOffHeap();

      // TODO: 1) dataRegion should be withStorage
      //       2) Persistence to Persistence
      //       3) Replicate to Replicate, Partition To Partition
      //       4) Offheap to Offheap
      if (!withStorage) {
        throw new IllegalStateException("The data region to create lucene index should be with storage");
      }

      // create PR fileRegion, but not to create its buckets for now
      final String fileRegionName = createFileRegionName();
      PartitionAttributes partitionAttributes = dataRegion.getPartitionAttributes();
      if (!fileRegionExists(fileRegionName)) {
        fileRegion = createFileRegion(regionShortCut, fileRegionName, partitionAttributes);
      }

      // create PR chunkRegion, but not to create its buckets for now
      final String chunkRegionName = createChunkRegionName();
      if (!chunkRegionExists(chunkRegionName)) {
        chunkRegion = createChunkRegion(regionShortCut, fileRegionName, partitionAttributes, chunkRegionName);
      }

      // we will create RegionDirectories on the fly when data comes in
      HeterogeneousLuceneSerializer mapper = new HeterogeneousLuceneSerializer(getFieldNames());
      repositoryManager = new PartitionedRepositoryManager(dataRegion, (PartitionedRegion)fileRegion, (PartitionedRegion)chunkRegion, mapper, analyzer);
      
      // create AEQ, AEQ listener and specify the listener to repositoryManager
      if (withPersistence) {
        createAEQWithPersistence();
      }
      else {
        createAEQ();
      }

      addExtension(dataRegion);
      hasInitialized = true;
    }
  }
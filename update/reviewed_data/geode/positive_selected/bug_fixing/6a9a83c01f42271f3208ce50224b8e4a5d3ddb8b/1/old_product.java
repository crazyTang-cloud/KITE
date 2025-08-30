  Region<ChunkKey, byte[]> createChunkRegion(final RegionShortcut regionShortCut,
                           final String fileRegionName,
                           final PartitionAttributes partitionAttributes, final String chunkRegionName) {
    return createRegion(chunkRegionName, regionShortCut, fileRegionName, partitionAttributes);
  }
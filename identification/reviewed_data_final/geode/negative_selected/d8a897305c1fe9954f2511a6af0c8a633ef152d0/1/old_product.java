  boolean fileRegionExists(String fileRegionName) {
    return cache.<String, File>getRegion(fileRegionName) != null;
  }
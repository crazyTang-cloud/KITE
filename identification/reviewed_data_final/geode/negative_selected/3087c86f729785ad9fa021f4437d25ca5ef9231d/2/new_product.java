  long getFreeHugeMemory() {
    long hugeFree = 0;
    for (OffHeapStoredObject c: this.hugeChunkSet) {
      hugeFree += c.getSize();
    }
    return hugeFree;
  }
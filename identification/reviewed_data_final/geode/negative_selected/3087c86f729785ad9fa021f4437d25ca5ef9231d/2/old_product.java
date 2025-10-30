  long getFreeHugeMemory() {
    long hugeFree = 0;
    for (ObjectChunk c: this.hugeChunkSet) {
      hugeFree += c.getSize();
    }
    return hugeFree;
  }
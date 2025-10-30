  long getFreeFragmentMemory() {
    long result = 0;
    for (Fragment f: this.fragmentList) {
      int freeSpace = f.freeSpace();
      if (freeSpace >= ObjectChunk.MIN_CHUNK_SIZE) {
        result += freeSpace;
      }
    }
    return result;
  }
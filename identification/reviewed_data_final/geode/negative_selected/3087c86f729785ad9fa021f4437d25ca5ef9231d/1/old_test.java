  public void freeFragmentMemoryDefault() {
    setUpSingleSlabManager();
    
    assertThat(this.freeListManager.getFreeFragmentMemory()).isEqualTo(DEFAULT_SLAB_SIZE);
  }
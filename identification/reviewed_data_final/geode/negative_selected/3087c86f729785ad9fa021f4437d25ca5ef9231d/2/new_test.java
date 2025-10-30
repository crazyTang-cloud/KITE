  public void freeHugeMemoryDefault() {
    setUpSingleSlabManager();
    
    assertThat(this.freeListManager.getFreeHugeMemory()).isZero();
  }
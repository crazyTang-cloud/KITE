	public List<MemorySegment> dispose()
	{
		this.freeMemory.addAll(this.sortIndex);
		this.freeMemory.addAll(this.recordBuffers);
		
		this.recordBuffers.clear();
		this.sortIndex.clear();
		
		return this.freeMemory;
	}
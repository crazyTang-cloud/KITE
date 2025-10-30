	public boolean write(T record) throws IOException
	{
		//check whether we need a new memory segment for the sort index
		if (this.currentSortIndexOffset > this.lastIndexEntryOffset) {
			if (memoryAvailable()) {
				this.currentSortIndexSegment = nextMemorySegment();
				this.sortIndex.add(this.currentSortIndexSegment);
				this.currentSortIndexOffset = 0;
				this.sortIndexBytes += this.segmentSize;
			}
			else return false;
		}
		
		// add the pointer and the normalized key
		this.currentSortIndexSegment.putLong(this.currentSortIndexOffset, this.currentDataBufferOffset);
		this.comparator.putNormalizedKey(record, this.currentSortIndexSegment.getBackingArray(), this.currentSortIndexSegment.translateOffset(this.currentSortIndexOffset + OFFSET_LEN), this.numKeyBytes);
		
		// serialize the record into the data buffers
		try {
			this.serializer.serialize(record, this.recordCollector);
			this.currentSortIndexOffset += this.indexEntrySize;
			this.currentDataBufferOffset = this.recordCollector.getCurrentOffset();
			this.numRecords++;
			return true;
		} catch (EOFException eofex) {
			return false;
		}
	}
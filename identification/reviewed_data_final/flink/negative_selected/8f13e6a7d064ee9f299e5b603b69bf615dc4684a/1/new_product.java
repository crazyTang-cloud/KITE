	public boolean nextRecord() throws IOException
	{
		final ProbeIterator probeIter = this.probeIterator;
		final Key[] keyHolders = this.keyHolders;
		
		PactRecord next;
		while ((next = probeIter.next()) != null)
		{
			if (!next.getFieldsInto(this.keyFields, keyHolders)) {
				throw new NullKeyFieldException(); 
			}
			
			final int hash = hash(keyHolders, this.currentRecursionDepth);
			final int posHashCode = hash % this.numBuckets;
			
			// get the bucket for the given hash code
			final int bucketArrayPos = posHashCode >> this.bucketsPerSegmentBits;
			final int bucketInSegmentOffset = (posHashCode & this.bucketsPerSegmentMask) << NUM_INTRA_BUCKET_BITS;
			final MemorySegment bucket = this.buckets[bucketArrayPos];
			
			// get the basic characteristics of the bucket
			final int partitionNumber = bucket.get(bucketInSegmentOffset + HEADER_PARTITION_OFFSET);
			final Partition p = this.partitionsBeingBuilt.get(partitionNumber);
			
			// for an in-memory partition, process set the return iterators, else spill the probe records
			if (p.isInMemory()) {
				this.bucketIterator.set(bucket, p.overflowSegments, p.inMemoryBuffers, keyHolders, hash, bucketInSegmentOffset);
				return true;
			}
			else {
				p.insertIntoProbeBuffer(next);
			}
		}
		
		// -------------- partition done ---------------
		
		// finalize and cleanup the partitions of the current table
		int buffersAvailable = 0;
		for (int i = 0; i < this.partitionsBeingBuilt.size(); i++) {
			Partition p = this.partitionsBeingBuilt.get(i);
			buffersAvailable += p.finalizeProbePhase(this.availableMemory, this.partitionsPending);
		}
		this.partitionsBeingBuilt.clear();
		this.writeBehindBuffersAvailable += buffersAvailable;
		
		// release the table memory
		releaseTable();
		
//		// check that the memory segment book-keeping did not go wrong
//		if (DEBUG_CHECKS) {
//			HashSet<MemorySegment> segSet = new HashSet<MemorySegment>();
//			for (int i = 0; i < this.availableMemory.size(); i++) {
//				MemorySegment seg = this.availableMemory.get(i);
//				if (seg == null) {
//					throw new RuntimeException("Bookkeeping error: null booked as Memory Segment.");
//				}
//				if (segSet.contains(seg)) {
//					throw new RuntimeException("Bookkeeping error: Available Memory Segment booked twice.");
//				}
//				segSet.add(seg);
//			}
//			HashSet<MemorySegment> wbSet = new HashSet<MemorySegment>();
//			Iterator<MemorySegment> wbIter = this.writeBehindBuffers.iterator();
//			while (wbIter.hasNext()) {
//				MemorySegment seg = wbIter.next();
//				if (seg == null) {
//					throw new RuntimeException("Bookkeeping error: null booked as Memory Segment.");
//				}
//				if (segSet.contains(seg)) {
//					throw new RuntimeException("Bookkeeping error: Write-behind buffer also occurred as available memory.");
//				}
//				if (wbSet.contains(seg)) {
//					throw new RuntimeException("Bookkeeping error: Write-behind buffer booked twice");
//				}
//				wbSet.add(seg);
//			}			
//		}
		
		// check if there are pending partitions
		if (!this.partitionsPending.isEmpty())
		{
			final Partition p = this.partitionsPending.get(0);
			
			// build the next table
			buildTableFromSpilledPartition(p);
			
			// set the probe side - gather memory segments for reading
			LinkedBlockingQueue<MemorySegment> returnQueue = new LinkedBlockingQueue<MemorySegment>();
			this.currentSpilledProbeSide = this.ioManager.createBlockChannelReader(p.probeSideChannel.getChannelID(), returnQueue);
			
			List<MemorySegment> memory = new ArrayList<MemorySegment>();
			memory.add(getNextBuffer());
			memory.add(getNextBuffer());
			
			BlockReaderIterator probeReader = new BlockReaderIterator(this.currentSpilledProbeSide, returnQueue, memory, this.availableMemory, p.probeBlockCounter);
			this.probeIterator.set(probeReader);
			
			// unregister the pending partition
			this.partitionsPending.remove(0);
			this.currentRecursionDepth = p.recursionLevel + 1;
			
			// recursively get the next
			return nextRecord();
		}
		else {
			// no more data
			return false;
		}
	}
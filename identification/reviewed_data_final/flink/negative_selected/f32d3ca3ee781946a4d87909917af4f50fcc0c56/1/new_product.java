	public boolean bind(MemorySegment memory) {
		if (super.bind(memory)) {
			// accounting
			int segmentSize = memory.size();

			int recordCapacity = (int) (segmentSize * kvindicesperc);
			recordCapacity -= recordCapacity % RECSIZE;
			recordCapacity /= RECSIZE;

			kvoffsets = new int[recordCapacity];
			kvindices = new int[recordCapacity * ACCTSIZE];

			// reset counters
			reset();
			return true;
		} else {
			return false;
		}
	}
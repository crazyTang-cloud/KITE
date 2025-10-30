	public void testWrite() throws Exception {
		// allocate memory segment
		MemorySegment memory = memoryManager.allocate(MEMORY_SIZE);

		int writtenPairs = 0, readPairs = 0;

		// write pairs to buffer
		{
			TestData.Generator generator = new TestData.Generator(SEED, KEY_MAX, VALUE_LENGTH, KeyMode.SORTED,
				ValueMode.FIX_LENGTH);
			BufferSortable<TestData.Key, TestData.Value> buffer = newSortBuffer(memory, OFFSETS_PERCENTAGE);
			int writtenBytes = 0;
			KeyValuePair<TestData.Key, TestData.Value> pair = generator.next();
			while (buffer.write(pair)) {
				writtenBytes += generator.sizeOf(pair) + Integer.SIZE / 8;
				writtenPairs++;
				pair = generator.next();
			}
			LOG.info("Written " + writtenPairs + " pairs to buffer which occupied " + writtenBytes + " of "
				+ MEMORY_SIZE + " bytes.");
			memory = buffer.unbind();
		}

		// read pairs from memory
		{
			Buffer.Input buffer = new Buffer.Input();
			buffer.bind(memory);
			KeyValuePair<TestData.Key, TestData.Value> pair = new KeyValuePair<TestData.Key, TestData.Value>(
				new TestData.Key(), new TestData.Value());
			while (buffer.read(pair)) {
				readPairs++;
			}
			LOG.info("Read " + readPairs + " pairs from buffer.");
			memory = buffer.unbind();
		}

		// assert
		Assert.assertEquals(writtenPairs, readPairs);

		// release the memory occupied by the buffers
		memoryManager.release(memory);
	}
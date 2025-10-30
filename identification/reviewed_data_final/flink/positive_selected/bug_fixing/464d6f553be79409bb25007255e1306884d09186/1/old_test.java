	public void testConsumeSpillablePartitionSpilledDuringConsume() throws Exception {
		ResultPartition parent = mock(ResultPartition.class);
		SpillableSubpartition partition = new SpillableSubpartition(
			0,
			parent,
			ioManager);

		Buffer buffer = new Buffer(MemorySegmentFactory.allocateUnpooledSegment(4096), FreeingBufferRecycler.INSTANCE);
		buffer.retain();
		buffer.retain();

		partition.add(buffer);
		partition.add(buffer);
		partition.add(buffer);
		partition.finish();

		AwaitableBufferAvailablityListener listener = new AwaitableBufferAvailablityListener();
		SpillableSubpartitionView reader = (SpillableSubpartitionView) partition.createReadView(new TestInfiniteBufferProvider(), listener);

		// Initial notification
		assertEquals(1, listener.getNumNotifiedBuffers());

		Buffer read = reader.getNextBuffer();
		assertNotNull(read);
		read.recycle();
		assertEquals(2, listener.getNumNotifiedBuffers());

		// Spill now
		assertEquals(2, partition.releaseMemory());

		listener.awaitNotifications(4, 30_000);
		assertEquals(4, listener.getNumNotifiedBuffers());

		read = reader.getNextBuffer();
		assertNotNull(read);
		read.recycle();

		read = reader.getNextBuffer();
		assertNotNull(read);
		read.recycle();

		// End of partition
		read = reader.getNextBuffer();
		assertNotNull(read);
		assertEquals(EndOfPartitionEvent.class, EventSerializer.fromBuffer(read, ClassLoader.getSystemClassLoader()).getClass());
		read.recycle();
	}
	public void testConsumeSpilledPartition() throws Exception {
		SpillableSubpartition partition = createSubpartition();

		Buffer buffer = new Buffer(MemorySegmentFactory.allocateUnpooledSegment(4096), FreeingBufferRecycler.INSTANCE);
		buffer.retain();
		buffer.retain();

		partition.add(buffer);
		partition.add(buffer);
		partition.add(buffer);
		assertEquals(3, partition.getTotalNumberOfBuffers());
		assertEquals(4096 * 3, partition.getTotalNumberOfBytes());

		assertEquals(3, partition.getTotalNumberOfBuffers());
		assertEquals(3, partition.getBuffersInBacklog());
		assertEquals(4096 * 3, partition.getTotalNumberOfBytes());

		assertFalse(buffer.isRecycled());
		assertEquals(3, partition.releaseMemory());
		// now the buffer may be freed, depending on the timing of the write operation
		// -> let's do this check at the end of the test (to save some time)
		// stil same statistics
		assertEquals(3, partition.getTotalNumberOfBuffers());
		assertEquals(4096 * 3, partition.getTotalNumberOfBytes());

		// now the buffer may be freed, depending on the timing of the write operation
		// -> let's do this check at the end of the test (to save some time)
		// still same statistics
		assertEquals(3, partition.getTotalNumberOfBuffers());
		assertEquals(3, partition.getBuffersInBacklog());
		assertEquals(4096 * 3, partition.getTotalNumberOfBytes());

		partition.finish();
		// + one EndOfPartitionEvent
		assertEquals(4, partition.getTotalNumberOfBuffers());
		assertEquals(4096 * 3 + 4, partition.getTotalNumberOfBytes());

		// + one EndOfPartitionEvent
		assertEquals(4, partition.getTotalNumberOfBuffers());
		assertEquals(3, partition.getBuffersInBacklog());
		assertEquals(4096 * 3 + 4, partition.getTotalNumberOfBytes());

		BufferAvailabilityListener listener = spy(new AwaitableBufferAvailablityListener());
		SpilledSubpartitionView reader = (SpilledSubpartitionView) partition.createReadView(listener);

		verify(listener, times(1)).notifyBuffersAvailable(eq(4L));

		BufferAndBacklog read = reader.getNextBuffer();
		assertNotNull(read);
		assertEquals(2, partition.getBuffersInBacklog());
		assertEquals(partition.getBuffersInBacklog(), read.buffersInBacklog());
		assertNotSame(buffer, read);
		assertFalse(read.buffer().isRecycled());
		read.buffer().recycle();
		assertTrue(read.buffer().isRecycled());

		read = reader.getNextBuffer();
		assertNotNull(read);
		assertEquals(1, partition.getBuffersInBacklog());
		assertEquals(partition.getBuffersInBacklog(), read.buffersInBacklog());
		assertNotSame(buffer, read);
		assertFalse(read.buffer().isRecycled());
		read.buffer().recycle();
		assertTrue(read.buffer().isRecycled());

		read = reader.getNextBuffer();
		assertNotNull(read);
		assertEquals(0, partition.getBuffersInBacklog());
		assertEquals(partition.getBuffersInBacklog(), read.buffersInBacklog());
		assertNotSame(buffer, read);
		assertFalse(read.buffer().isRecycled());
		read.buffer().recycle();
		assertTrue(read.buffer().isRecycled());

		// End of partition
		read = reader.getNextBuffer();
		assertNotNull(read);
		assertEquals(0, partition.getBuffersInBacklog());
		assertEquals(partition.getBuffersInBacklog(), read.buffersInBacklog());
		assertEquals(EndOfPartitionEvent.class,
			EventSerializer.fromBuffer(read.buffer(), ClassLoader.getSystemClassLoader()).getClass());
		assertFalse(read.buffer().isRecycled());
		read.buffer().recycle();
		assertTrue(read.buffer().isRecycled());

		// finally check that the buffer has been freed after a successful (or failed) write
		final long deadline = System.currentTimeMillis() + 30_000L; // 30 secs
		while (!buffer.isRecycled() && System.currentTimeMillis() < deadline) {
			Thread.sleep(1);
		}
		assertTrue(buffer.isRecycled());
	}
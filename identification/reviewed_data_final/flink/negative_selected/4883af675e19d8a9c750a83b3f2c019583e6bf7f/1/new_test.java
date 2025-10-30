	public void testExceptionWhenMultipleConsumers() throws IOException {
		queue.getQueueIterator(Optional.<BufferProvider>absent());

		// This queue is only consumable once, so this should throw an Exception
		queue.getQueueIterator(Optional.<BufferProvider>absent());
	}
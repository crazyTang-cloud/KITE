	public synchronized boolean add(Buffer buffer) throws IOException {
		checkNotNull(buffer);

		synchronized (buffers) {
			if (isFinished || isReleased) {
				buffer.recycle();
				return false;
			}

			if (spillWriter == null) {
				buffers.add(buffer);
				// The number of buffers are needed later when creating
				// the read views. If you ever remove this line here,
				// make sure to still count the number of buffers.
				updateStatistics(buffer);
				increaseBuffersInBacklog(buffer);

				return true;
			}
		}

		// Didn't return early => go to disk
		try {
			// retain buffer for updateStatistics() below
			spillWriter.writeBlock(buffer.retain());
			synchronized (buffers) {
				// See the note above, but only do this if the buffer was correctly added!
				updateStatistics(buffer);
				increaseBuffersInBacklog(buffer);
			}
		} finally {
			buffer.recycle();
		}

		return true;
	}
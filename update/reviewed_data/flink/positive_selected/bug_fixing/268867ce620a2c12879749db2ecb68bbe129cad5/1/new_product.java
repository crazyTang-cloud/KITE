	public void onBuffer(Buffer buffer, int sequenceNumber, int backlog) throws IOException {
		boolean success = false;

		try {
			synchronized (receivedBuffers) {
				if (!isReleased.get()) {
					if (expectedSequenceNumber == sequenceNumber) {
						int available = receivedBuffers.size();

						receivedBuffers.add(buffer);
						expectedSequenceNumber++;

						if (available == 0) {
							notifyChannelNonEmpty();
						}

						success = true;
					} else {
						onError(new BufferReorderingException(expectedSequenceNumber, sequenceNumber));
					}
				}
			}

			if (success && backlog >= 0) {
				onSenderBacklog(backlog);
			}
		} finally {
			if (!success) {
				buffer.recycle();
			}
		}
	}
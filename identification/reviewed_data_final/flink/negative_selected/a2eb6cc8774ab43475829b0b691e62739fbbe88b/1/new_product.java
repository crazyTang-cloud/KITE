	public BufferOrEvent getNextNonBlocked() throws IOException, InterruptedException {
		// If there are non-processed buffers from the previously blocked ones,
		// we get the next
		BufferOrEvent bufferOrEvent = getNonProcessed();

		if (bufferOrEvent != null) {
			return bufferOrEvent;
		} else if (blockedNonProcessed.isEmpty() && inputFinished) {
			return endOfStreamEvent;
		} else {
			// If no non-processed, get new from input
			while (true) {
				if (!inputFinished) {
					// We read the next buffer from the inputgate
					bufferOrEvent = inputGate.getNextBufferOrEvent();

					if (!bufferOrEvent.isBuffer()
							&& bufferOrEvent.getEvent() instanceof EndOfPartitionEvent) {
						if (inputGate.isFinished()) {
							// store the event for later if the channel is
							// closed
							endOfStreamEvent = bufferOrEvent;
							inputFinished = true;
						}

					} else {
						if (isBlocked(bufferOrEvent.getChannelIndex())) {
							// If channel blocked we just store it
							blockedNonProcessed.add(new SpillingBufferOrEvent(bufferOrEvent,
									bufferSpiller, spillReader));
						} else {
							return bufferOrEvent;
						}
					}
				} else {
					actOnAllBlocked();
					return getNextNonBlocked();
				}
			}
		}
	}
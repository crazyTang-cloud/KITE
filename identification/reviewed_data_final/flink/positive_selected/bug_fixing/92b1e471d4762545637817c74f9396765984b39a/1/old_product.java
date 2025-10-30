	public void close() throws IOException {
		// propagate exceptions
		flush();
		
		if (outputFlusher != null) {
			try {
				outputFlusher.terminate();
				outputFlusher.join();
			}
			catch (InterruptedException e) {
				// ignore on close
			}
		}

		// final check for asynchronous errors, before we exit with a green light
		checkErroneous();
	}
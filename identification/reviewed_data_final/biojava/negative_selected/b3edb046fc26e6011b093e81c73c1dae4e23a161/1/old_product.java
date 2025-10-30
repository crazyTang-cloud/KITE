	public void close() {
		try {
			bufferedReader.close();
			this.closed = true;
		} catch (IOException e) {
			logger.error("Couldn't close the reader. {}", e.getMessage());
			this.closed = false;
		}
	}
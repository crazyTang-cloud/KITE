	public void shutdown() throws IOException{
		try {
			run();
		} catch (Throwable t) {
			LOG.warn("Failed to run clean up task before shutdown", t);
		}

		blobService.close();
		cleanupTimer.cancel();
	}
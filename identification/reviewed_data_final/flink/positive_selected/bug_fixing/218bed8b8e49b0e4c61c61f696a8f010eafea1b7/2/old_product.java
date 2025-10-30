	public void shutdown(JobStatus jobStatus) throws Exception {
		try {
			LOG.info("Shutting down");

			for (CompletedCheckpoint checkpoint : checkpoints) {
				checkpoint.discard(jobStatus);
			}
		} finally {
			checkpoints.clear();
		}
	}
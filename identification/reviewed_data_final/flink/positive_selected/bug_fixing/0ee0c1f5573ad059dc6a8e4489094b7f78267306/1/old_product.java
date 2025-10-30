	public void registerJob(JobID id, Collection<BlobKey> requiredJarFiles) throws IOException {
		registerTask(id, JOB_ATTEMPT_ID, requiredJarFiles);
	}
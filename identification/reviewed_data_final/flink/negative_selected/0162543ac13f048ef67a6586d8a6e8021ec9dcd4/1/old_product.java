	public boolean discardOnShutdown(JobStatus jobStatus, SharedStateRegistry sharedStateRegistry) throws Exception {

		if (jobStatus == JobStatus.FINISHED && props.discardOnJobFinished() ||
				jobStatus == JobStatus.CANCELED && props.discardOnJobCancelled() ||
				jobStatus == JobStatus.FAILED && props.discardOnJobFailed() ||
				jobStatus == JobStatus.SUSPENDED && props.discardOnJobSuspended()) {

			new StoredDiscardStrategy(sharedStateRegistry).discard();
			return true;
		} else {
			if (externalPointer != null) {
				LOG.info("Persistent checkpoint with ID {} at '{}' not discarded.",
						checkpointID, externalPointer);
			}

			return false;
		}
	}
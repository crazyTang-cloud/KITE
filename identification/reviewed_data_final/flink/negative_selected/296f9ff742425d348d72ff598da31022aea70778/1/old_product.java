	public TaskStateSnapshot retrieveLocalState(long checkpointID) {

		TaskStateSnapshot snapshot;
		synchronized (lock) {
			snapshot = storedTaskStateByCheckpointID.get(checkpointID);
		}

		if (LOG.isTraceEnabled()) {
			LOG.trace("Found entry for local state for checkpoint {} in subtask ({} - {} - {}) : {}",
				checkpointID, jobID, jobVertexID, subtaskIndex, snapshot);
		} else if (LOG.isDebugEnabled()) {
			LOG.debug("Found entry for local state for checkpoint {} in subtask ({} - {} - {})",
				checkpointID, jobID, jobVertexID, subtaskIndex);
		}

		return snapshot != NULL_DUMMY ? snapshot : null;
	}
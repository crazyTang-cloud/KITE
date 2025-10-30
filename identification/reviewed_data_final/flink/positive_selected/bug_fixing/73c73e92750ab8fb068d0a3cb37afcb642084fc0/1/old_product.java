	public List<SuccessfulCheckpoint> getSuccessfulCheckpoints() {
		synchronized (lock) {
			return new ArrayList<SuccessfulCheckpoint>(this.completedCheckpoints);
		}
	}
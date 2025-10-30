	public void setClosureMode(ClosureMode clusterMode) {
		if (clusterMode == null)
			throw new NullPointerException("clusterMode must not be null");

		this.closureMode = clusterMode;
	}
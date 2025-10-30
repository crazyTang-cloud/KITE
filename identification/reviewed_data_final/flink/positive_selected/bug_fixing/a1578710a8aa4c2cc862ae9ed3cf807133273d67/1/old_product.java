	public void start(final UUID leaderSessionID) throws Exception {
		if (LEADER_ID_UPDATER.compareAndSet(this, null, leaderSessionID)) {
			// make sure we receive RPC and async calls
			super.start();

			log.info("JobManager started as leader {} for job {}", leaderSessionID, jobGraph.getJobID());
			runAsync(this::startJobExecution);
		}
		else {
			log.warn("Job already started with leader ID {}, ignoring this start request.", leaderSessionID);
		}
	}
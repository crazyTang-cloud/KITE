	public void cancelExecution() {
		LOG.info("Canceling Task " + this.taskName);
		if (this.executingThread == null) {
			LOG.error("cancelExecution for " + this.taskName+" called without having created an execution thread before");
			return;
		}

		this.isCanceled = true;

		// Change state
		changeExecutionState(ExecutionState.CANCELING, null);

		// Request user code to shut down
		try {
			this.invokable.cancel();
		} catch (Exception e) {
			LOG.error(StringUtils.stringifyException(e));
		}

		// Continuously interrupt the user thread until it changed to state CANCELED
		while (true) {

			this.executingThread.interrupt();

			if (this.executionState == ExecutionState.CANCELED) {
				break;
			}

			try {
				Thread.sleep(100);
			} catch (InterruptedException e) {
				break;
			}
		}
	}
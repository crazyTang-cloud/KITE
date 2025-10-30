	public void cancelExecution() {

		if (this.executingThread == null) {
			LOG.error("stopExecution called without having created an execution thread before");
			return;
		}

		this.isCanceled = true;

		// Change state
		changeExecutionState(ExecutionState.CANCELLING, null);

		// Request user code to shut down
		try {
			this.invokable.cancel();
		} catch (Exception e) {
			LOG.error(StringUtils.stringifyException(e));
		}

		// Interrupt the executing thread
		this.executingThread.interrupt();
	}
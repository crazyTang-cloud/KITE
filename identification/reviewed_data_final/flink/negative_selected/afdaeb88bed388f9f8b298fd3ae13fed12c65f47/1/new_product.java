	public void run() {
		this.errorHandlers.clear();
		try {
			ExecutionGraph eg = this.getExecutionGraph();
			this.localScheduler = new LocalScheduler(this, MockInstanceManager.INSTANCE);
			this.inputSplitManager.registerJob(eg);
			this.localScheduler.schedulJob(eg);
			this.execute(eg);
		} catch (final Exception e) {
			Assert.fail("plan scheduling: " + StringUtils.stringifyException(e));
		}

		for (ExecutionExceptionHandler errorHandler : this.errorHandlers)
			// these fields are set by the ExecutionExceptionHandler in case of error
			if (errorHandler.executionError != null)
				Assert.fail(String.format("Error @ %s: %s", errorHandler.executionVertex.getName(),
					errorHandler.executionError));

		try {
			this.validateResults();
		} finally {
			try {
				this.close();
			} catch (IOException e) {
			}
		}
	}
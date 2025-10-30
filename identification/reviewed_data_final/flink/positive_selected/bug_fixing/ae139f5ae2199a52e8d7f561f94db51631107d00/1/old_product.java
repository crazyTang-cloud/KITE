	public TaskOperationResult cancelTask(JobVertexID vertexId, int subtaskIndex, ExecutionAttemptID executionId) throws IOException {

		final Task task = this.runningTasks.get(executionId);

		if (task == null) {
			return new TaskOperationResult(vertexId, subtaskIndex, executionId, false, "No task with that execution ID was found.");
		}

		// Pass call to executor service so IPC thread can return immediately
		final Runnable r = new Runnable() {
			@Override
			public void run() {
				task.cancelExecution();
			}
		};
		this.executorService.execute(r);

		// return success
		return new TaskOperationResult(vertexId, subtaskIndex, executionId, true);
	}
	public void abortDeclined() throws Exception {
		try {
			onCompletionPromise.completeExceptionally(new Exception("Checkpoint was declined (tasks not ready)"));
		} finally {
			dispose(true);
		}
	}
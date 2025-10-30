	public void abortDeclined() {
		try {
			onCompletionPromise.completeExceptionally(new Exception("Checkpoint was declined (tasks not ready)"));
		} finally {
			dispose(true);
		}
	}
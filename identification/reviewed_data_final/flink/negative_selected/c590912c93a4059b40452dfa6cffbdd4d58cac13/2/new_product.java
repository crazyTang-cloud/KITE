	public void abortExpired() {
		try {
			onCompletionPromise.completeExceptionally(new Exception("Checkpoint expired before completing"));
		} finally {
			dispose(true);
		}
	}
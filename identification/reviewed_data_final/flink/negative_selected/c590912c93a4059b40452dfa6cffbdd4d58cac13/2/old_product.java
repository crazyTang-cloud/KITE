	public void abortExpired() throws Exception {
		try {
			onCompletionPromise.completeExceptionally(new Exception("Checkpoint expired before completing"));
		} finally {
			dispose(true);
		}
	}
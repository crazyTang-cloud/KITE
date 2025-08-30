	public CompletableFuture<Void> getTerminationFuture() {
		return CompletableFuture.runAsync(
			actorSystem::awaitTermination,
			getExecutor());
	}
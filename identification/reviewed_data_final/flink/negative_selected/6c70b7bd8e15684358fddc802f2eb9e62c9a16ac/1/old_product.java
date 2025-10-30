	public CompletableFuture<Acknowledge> registerTaskManager(final ResourceID resourceID) {
		registeredTaskManagers.add(resourceID);

		return CompletableFuture.completedFuture(Acknowledge.get());
	}
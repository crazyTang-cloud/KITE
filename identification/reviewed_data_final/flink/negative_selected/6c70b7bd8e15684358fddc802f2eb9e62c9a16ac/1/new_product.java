	public CompletableFuture<Acknowledge> registerTaskManager(final ResourceID resourceID) {
		log.debug("Register new TaskExecutor {}.", resourceID);
		registeredTaskManagers.add(resourceID);

		return CompletableFuture.completedFuture(Acknowledge.get());
	}
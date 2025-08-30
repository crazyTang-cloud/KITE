	public CompletableFuture<Acknowledge> releaseTaskManager(final ResourceID resourceId) {
		if (registeredTaskManagers.remove(resourceId)) {
			releaseTaskManagerInternal(resourceId);
		}

		return CompletableFuture.completedFuture(Acknowledge.get());
	}
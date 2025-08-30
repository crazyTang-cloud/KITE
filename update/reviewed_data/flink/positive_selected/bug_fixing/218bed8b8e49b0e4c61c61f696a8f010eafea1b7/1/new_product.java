	public void addCheckpoint(final CompletedCheckpoint checkpoint, final SharedStateRegistry sharedStateRegistry) throws Exception {
		checkNotNull(checkpoint, "Checkpoint");
		
		final String path = checkpointIdToPath(checkpoint.getCheckpointID());
		final RetrievableStateHandle<CompletedCheckpoint> stateHandle;

		// First add the new one. If it fails, we don't want to loose existing data.
		stateHandle = checkpointsInZooKeeper.add(path, checkpoint);

		checkpointStateHandles.addLast(new Tuple2<>(stateHandle, path));

		// Register all shared states in the checkpoint
		checkpoint.registerSharedStates(sharedStateRegistry);

		// Everything worked, let's remove a previous checkpoint if necessary.
		while (checkpointStateHandles.size() > maxNumberOfCheckpointsToRetain) {
			try {
				removeSubsumed(checkpointStateHandles.removeFirst(), sharedStateRegistry);
			} catch (Exception e) {
				LOG.warn("Failed to subsume the old checkpoint", e);
			}
		}

		LOG.debug("Added {} to {}.", checkpoint, path);
	}
	public void testShutdownDiscardsCheckpoints() throws Exception {
		CompletedCheckpointStore store = createCompletedCheckpoints(1);
		SharedStateRegistry sharedStateRegistry = new SharedStateRegistry();
		TestCompletedCheckpoint checkpoint = createCheckpoint(0);
		Collection<TaskState> taskStates = checkpoint.getTaskStates().values();

		store.addCheckpoint(checkpoint, sharedStateRegistry);
		assertEquals(1, store.getNumberOfRetainedCheckpoints());
		verifyCheckpointRegistered(taskStates, sharedStateRegistry);

		store.shutdown(JobStatus.FINISHED, sharedStateRegistry);
		assertEquals(0, store.getNumberOfRetainedCheckpoints());
		assertTrue(checkpoint.isDiscarded());
		verifyCheckpointDiscarded(taskStates);
	}
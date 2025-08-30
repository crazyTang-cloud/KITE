	public void testFinalizeCheckpoint() throws Exception {
		TaskState state = mock(TaskState.class);
		PendingCheckpoint pending = createPendingCheckpoint();
		PendingCheckpointTest.setTaskState(pending, state);

		pending.acknowledgeTask(ATTEMPT_ID, null, 0, null);

		CompletedCheckpoint checkpoint = pending.finalizeCheckpoint();

		// Does discard state
		checkpoint.discard(ClassLoader.getSystemClassLoader());
		verify(state, times(1)).discard(Matchers.any(ClassLoader.class));
	}
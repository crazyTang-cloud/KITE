	public void testFinalizeCheckpoint() throws Exception {
		TaskState state = mock(TaskState.class);
		PendingCheckpoint pending = createPendingCheckpoint();
		PendingCheckpointTest.setTaskState(pending, state);

		pending.acknowledgeTask(ATTEMPT_ID, null, null);

		CompletedCheckpoint checkpoint = pending.finalizeCheckpoint();

		// Does discard state
		checkpoint.discardState();
		verify(state, times(1)).discardState();
	}
	public void testAbortDiscardsState() throws Exception {
		CheckpointProperties props = new CheckpointProperties(false, true, false, false, false, false, false);
		TaskState state = mock(TaskState.class);

		String targetDir = tmpFolder.newFolder().getAbsolutePath();

		// Abort declined
		PendingCheckpoint pending = createPendingCheckpoint(props, targetDir);
		setTaskState(pending, state);

		pending.abortDeclined();
		verify(state, times(1)).discardState();

		// Abort error
		Mockito.reset(state);

		pending = createPendingCheckpoint(props, targetDir);
		setTaskState(pending, state);

		pending.abortError(new Exception("Expected Test Exception"));
		verify(state, times(1)).discardState();

		// Abort expired
		Mockito.reset(state);

		pending = createPendingCheckpoint(props, targetDir);
		setTaskState(pending, state);

		pending.abortExpired();
		verify(state, times(1)).discardState();

		// Abort subsumed
		Mockito.reset(state);

		pending = createPendingCheckpoint(props, targetDir);
		setTaskState(pending, state);

		pending.abortSubsumed();
		verify(state, times(1)).discardState();
	}
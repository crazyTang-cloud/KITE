	public void testSavepointProperties() {
		CheckpointProperties props = CheckpointProperties.forStandardSavepoint();

		assertTrue(props.forceCheckpoint());
		assertTrue(props.externalizeCheckpoint());
		assertFalse(props.discardOnSubsumed());
		assertFalse(props.discardOnJobFinished());
		assertFalse(props.discardOnJobCancelled());
		assertFalse(props.discardOnJobFailed());
		assertFalse(props.discardOnJobSuspended());
	}
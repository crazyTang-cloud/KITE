	public void testExternalizedCheckpointProperties() {
		CheckpointProperties props = CheckpointProperties.forExternalizedCheckpoint(true);

		assertFalse(props.forceCheckpoint());
		assertTrue(props.externalizeCheckpoint());
		assertTrue(props.discardOnSubsumed());
		assertTrue(props.discardOnJobFinished());
		assertTrue(props.discardOnJobCancelled());
		assertFalse(props.discardOnJobFailed());
		assertTrue(props.discardOnJobSuspended());

		props = CheckpointProperties.forExternalizedCheckpoint(false);

		assertFalse(props.forceCheckpoint());
		assertTrue(props.externalizeCheckpoint());
		assertTrue(props.discardOnSubsumed());
		assertTrue(props.discardOnJobFinished());
		assertFalse(props.discardOnJobCancelled());
		assertFalse(props.discardOnJobFailed());
		assertFalse(props.discardOnJobSuspended());
	}
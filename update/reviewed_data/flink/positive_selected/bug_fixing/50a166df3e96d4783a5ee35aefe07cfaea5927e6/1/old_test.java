	public void testSimpleRollbackSavepoint() throws Exception {
		ApplicationID appId = new ApplicationID();
		JobID jobId = new JobID();

		ExecutionJobVertex[] jobVertices = new ExecutionJobVertex[] {
				mockExecutionJobVertex(jobId, new JobVertexID(), 4),
				mockExecutionJobVertex(jobId, new JobVertexID(), 4) };

		ExecutionVertex[] triggerVertices = jobVertices[0].getTaskVertices();
		ExecutionVertex[] ackVertices = new ExecutionVertex[8];

		int i = 0;
		for (ExecutionJobVertex jobVertex : jobVertices) {
			for (ExecutionVertex vertex : jobVertex.getTaskVertices()) {
				ackVertices[i++] = vertex;
			}
		}

		MockCheckpointIdCounter idCounter = new MockCheckpointIdCounter();
		StateStore<Savepoint> savepointStore = new HeapStateStore<>();

		SavepointCoordinator coordinator = createSavepointCoordinator(
				appId,
				jobId,
				60 * 1000,
				triggerVertices,
				ackVertices,
				new ExecutionVertex[] {},
				idCounter,
				savepointStore);

		Future<String> savepointPathFuture = coordinator.triggerSavepoint(1231273123);

		// Acknowledge all tasks
		for (ExecutionVertex vertex : ackVertices) {
			ExecutionAttemptID attemptId = vertex.getCurrentExecutionAttempt().getAttemptId();
			coordinator.receiveAcknowledgeMessage(new AcknowledgeCheckpoint(
					jobId, attemptId, 0, createSerializedStateHandle(vertex), 0));
		}

		String savepointPath = Await.result(savepointPathFuture, FiniteDuration.Zero());
		assertNotNull(savepointPath);

		// Rollback
		assertEquals(appId, coordinator.restoreSavepoint(
				createExecutionJobVertexMap(jobVertices),
				savepointPath));

		// Verify all executions have been reset
		for (ExecutionVertex vertex : ackVertices) {
			verify(vertex.getCurrentExecutionAttempt(), times(1)).setInitialState(
					any(SerializedValue.class), anyLong());
		}

		// Verify all promises removed
		assertEquals(0, getSavepointPromises(coordinator).size());

		// Verify checkpoint ID counter started
		assertTrue(idCounter.isStarted());

		coordinator.shutdown();
	}
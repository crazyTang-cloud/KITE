	public void testTriggerStackTraceSampleTimeout() throws Exception {
		int timeout = 100;

		coord = new StackTraceSampleCoordinator(system.dispatcher(), timeout);

		final ScheduledExecutorService scheduledExecutorService = new ScheduledThreadPoolExecutor(1);

		try {

			ExecutionVertex[] vertices = new ExecutionVertex[]{
				mockExecutionVertexWithTimeout(
					new ExecutionAttemptID(),
					ExecutionState.RUNNING,
					scheduledExecutorService,
					timeout)
			};

			CompletableFuture<StackTraceSample> sampleFuture = coord.triggerStackTraceSample(
				vertices, 1, Time.milliseconds(100L), 0);

			// Wait for the timeout
			Thread.sleep(timeout * 2);

			boolean success = false;
			for (int i = 0; i < 10; i++) {
				if (sampleFuture.isDone()) {
					success = true;
					break;
				}

				Thread.sleep(timeout);
			}

			assertTrue("Sample did not time out", success);

			try {
				sampleFuture.get();
				fail("Expected exception.");
			} catch (ExecutionException e) {
				assertTrue(e.getCause().getCause().getMessage().contains("Timeout"));
			}

			// Collect after the timeout (should be ignored)
			ExecutionAttemptID executionId = vertices[0].getCurrentExecutionAttempt().getAttemptId();
			coord.collectStackTraces(0, executionId, new ArrayList<StackTraceElement[]>());
		} finally {
			scheduledExecutorService.shutdownNow();
		}
	}
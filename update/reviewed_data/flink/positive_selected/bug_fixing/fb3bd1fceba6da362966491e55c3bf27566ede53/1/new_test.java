	public void testJobSubmission() throws Exception {
		TestingFatalErrorHandler fatalErrorHandler = new TestingFatalErrorHandler();
		HighAvailabilityServices haServices = new StandaloneHaServices(
			"localhost",
			"localhost",
			"localhost");
		HeartbeatServices heartbeatServices = new HeartbeatServices(1000L, 10000L);
		JobManagerRunner jobManagerRunner = mock(JobManagerRunner.class);

		final JobGraph jobGraph = mock(JobGraph.class);
		final JobID jobId = new JobID();
		when(jobGraph.getJobID()).thenReturn(jobId);

		final TestingDispatcher dispatcher = new TestingDispatcher(
			rpcService,
			Dispatcher.DISPATCHER_NAME,
			new Configuration(),
			haServices,
			mock(BlobServer.class),
			heartbeatServices,
			mock(MetricRegistry.class),
			fatalErrorHandler,
			jobManagerRunner,
			jobId);

		try {
			dispatcher.start();

			DispatcherGateway dispatcherGateway = dispatcher.getSelfGateway(DispatcherGateway.class);

			CompletableFuture<Acknowledge> acknowledgeFuture = dispatcherGateway.submitJob(jobGraph, HighAvailabilityServices.DEFAULT_LEADER_ID, timeout);

			acknowledgeFuture.get();

			verify(jobManagerRunner, Mockito.timeout(timeout.toMilliseconds())).start();

			// check that no error has occurred
			fatalErrorHandler.rethrowError();
		} finally {
			RpcUtils.terminateRpcEndpoint(dispatcher, timeout);
		}
	}
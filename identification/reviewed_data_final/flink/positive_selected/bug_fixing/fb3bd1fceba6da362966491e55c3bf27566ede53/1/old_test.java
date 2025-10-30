	public void testJobSubmission() throws Exception {
		TestingFatalErrorHandler fatalErrorHandler = new TestingFatalErrorHandler();
		RpcService rpcService = new TestingRpcService();
		HighAvailabilityServices haServices = new StandaloneHaServices("localhost", "localhost");
		HeartbeatServices heartbeatServices = new HeartbeatServices(1000L, 10000L);
		JobManagerRunner jobManagerRunner = mock(JobManagerRunner.class);

		final Time timeout = Time.seconds(5L);
		final JobGraph jobGraph = mock(JobGraph.class);
		final JobID jobId = new JobID();
		when(jobGraph.getJobID()).thenReturn(jobId);

		try {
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

			dispatcher.start();

			DispatcherGateway dispatcherGateway = dispatcher.getSelfGateway(DispatcherGateway.class);

			CompletableFuture<Acknowledge> acknowledgeFuture = dispatcherGateway.submitJob(jobGraph, timeout);

			acknowledgeFuture.get();

			verify(jobManagerRunner, Mockito.timeout(timeout.toMilliseconds())).start();

			// check that no error has occurred
			fatalErrorHandler.rethrowError();
		} finally {
			rpcService.stopService();
		}
	}
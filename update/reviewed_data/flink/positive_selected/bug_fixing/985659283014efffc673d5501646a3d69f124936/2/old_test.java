	public void testRequestKvStateWithIrrelevantRegistration() throws Exception {
		final JobGraph graph = createKvJobGraph();

		final JobMaster jobMaster = createJobMaster(
			configuration,
			graph,
			haServices,
			new TestingJobManagerSharedServicesBuilder().build(),
			heartbeatServices);

		CompletableFuture<Acknowledge> startFuture = jobMaster.start(jobMasterId, testingTimeout);
		final JobMasterGateway jobMasterGateway = jobMaster.getSelfGateway(JobMasterGateway.class);

		try {
			// wait for the start to complete
			startFuture.get(testingTimeout.toMilliseconds(), TimeUnit.MILLISECONDS);

			// register an irrelevant KvState
			try {
				jobMasterGateway.notifyKvStateRegistered(
					new JobID(),
					new JobVertexID(),
					new KeyGroupRange(0, 0),
					"any-name",
					new KvStateID(),
					new InetSocketAddress(InetAddress.getLocalHost(), 1233)).get();
				fail("Expected to fail with FlinkJobNotFoundException.");
			} catch (Exception e) {
				assertTrue(ExceptionUtils.findThrowable(e, FlinkJobNotFoundException.class).isPresent());
			}
		} finally {
			RpcUtils.terminateRpcEndpoint(jobMaster, testingTimeout);
		}
	}
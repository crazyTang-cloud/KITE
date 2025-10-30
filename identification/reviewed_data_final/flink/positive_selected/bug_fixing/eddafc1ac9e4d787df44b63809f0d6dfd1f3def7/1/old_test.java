	public void testTerminationFuture() throws ExecutionException, InterruptedException {
		final ActorSystem actorSystem = AkkaUtils.createDefaultActorSystem();
		final AkkaRpcService rpcService = new AkkaRpcService(actorSystem, Time.milliseconds(1000));

		Future<Void> terminationFuture = rpcService.getTerminationFuture();

		assertFalse(terminationFuture.isDone());

		FlinkFuture.supplyAsync(new Callable<Void>() {
			@Override
			public Void call() throws Exception {
				rpcService.stopService();

				return null;
			}
		}, actorSystem.dispatcher());

		terminationFuture.get();
	}
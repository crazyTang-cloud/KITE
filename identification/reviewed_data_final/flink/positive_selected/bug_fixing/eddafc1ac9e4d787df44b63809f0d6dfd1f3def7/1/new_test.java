	public void testTerminationFuture() throws ExecutionException, InterruptedException {
		final ActorSystem actorSystem = AkkaUtils.createDefaultActorSystem();
		final AkkaRpcService rpcService = new AkkaRpcService(actorSystem, Time.milliseconds(1000));

		CompletableFuture<Void> terminationFuture = rpcService.getTerminationFuture();

		assertFalse(terminationFuture.isDone());

		CompletableFuture.runAsync(() -> rpcService.stopService(), actorSystem.dispatcher());

		terminationFuture.get();
	}
	public Future<Void> getTerminationFuture() {
		return FlinkFuture.supplyAsync(new Callable<Void>(){
			@Override
			public Void call() throws Exception {
				actorSystem.awaitTermination();
				return null;
			}
		}, getExecutor());
	}
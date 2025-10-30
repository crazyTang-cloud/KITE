		public CompletableFuture<T> triggerCheckpoint(long checkpointId, long timestamp, final Executor executor) throws Exception {
			Executor wrappedExecutor = new Executor() {
				@Override
				public void execute(Runnable command) {
					executor.execute(new WrappedCommand(command));
				}
			};

			final Thread thread = Thread.currentThread();
			final ClassLoader originalClassLoader = thread.getContextClassLoader();
			thread.setContextClassLoader(userClassLoader);

			try {
				return hook.triggerCheckpoint(checkpointId, timestamp, wrappedExecutor);
			}
			finally {
				thread.setContextClassLoader(originalClassLoader);
			}
		}
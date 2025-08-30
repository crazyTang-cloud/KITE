	public void start(ResourceManagerId newResourceManagerId, Executor newMainThreadExecutor, ResourceManagerActions newResourceManagerActions) {
		LOG.info("Starting the SlotManager.");

		this.resourceManagerId = Preconditions.checkNotNull(newResourceManagerId);
		mainThreadExecutor = Preconditions.checkNotNull(newMainThreadExecutor);
		resourceManagerActions = Preconditions.checkNotNull(newResourceManagerActions);

		started = true;

		taskManagerTimeoutCheck = scheduledExecutor.scheduleWithFixedDelay(new Runnable() {
			@Override
			public void run() {
				mainThreadExecutor.execute(new Runnable() {
					@Override
					public void run() {
						checkTaskManagerTimeouts();
					}
				});
			}
		}, 0L, taskManagerTimeout.toMilliseconds(), TimeUnit.MILLISECONDS);

		slotRequestTimeoutCheck = scheduledExecutor.scheduleWithFixedDelay(new Runnable() {
			@Override
			public void run() {
				mainThreadExecutor.execute(new Runnable() {
					@Override
					public void run() {
						checkSlotRequestTimeouts();
					}
				});
			}
		}, 0L, slotRequestTimeout.toMilliseconds(), TimeUnit.MILLISECONDS);
	}
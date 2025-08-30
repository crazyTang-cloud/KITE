	public void start(UUID newLeaderId, Executor newMainThreadExecutor, ResourceManagerActions newResourceManagerActions) {
		LOG.info("Starting the SlotManager.");

		leaderId = Preconditions.checkNotNull(newLeaderId);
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
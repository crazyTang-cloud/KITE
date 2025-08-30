	public CompletableFuture<Void> scheduleForExecution(
			SlotProviderStrategy slotProviderStrategy,
			LocationPreferenceConstraint locationPreferenceConstraint,
			@Nonnull Set<AllocationID> allPreviousExecutionGraphAllocationIds) {

		assertRunningInJobMasterMainThread();
		try {
			final CompletableFuture<Execution> allocationFuture = allocateResourcesForExecution(
				slotProviderStrategy,
				locationPreferenceConstraint,
				allPreviousExecutionGraphAllocationIds);

			final CompletableFuture<Void> deploymentFuture;

			if (allocationFuture.isDone() || slotProviderStrategy.isQueuedSchedulingAllowed()) {
				deploymentFuture = allocationFuture.thenRun(ThrowingRunnable.unchecked(this::deploy));
			} else {
				deploymentFuture = FutureUtils.completedExceptionally(
					new IllegalArgumentException("The slot allocation future has not been completed yet."));
			}

			deploymentFuture.whenComplete(
				(Void ignored, Throwable failure) -> {
					if (failure != null) {
						final Throwable stripCompletionException = ExceptionUtils.stripCompletionException(failure);
						final Throwable schedulingFailureCause;

						if (stripCompletionException instanceof TimeoutException) {
							schedulingFailureCause = new NoResourceAvailableException(
								"Could not allocate enough slots to run the job. " +
									"Please make sure that the cluster has enough resources.");
						} else {
							schedulingFailureCause = stripCompletionException;
						}
						markFailed(schedulingFailureCause);
					}
				});

			return deploymentFuture;
		} catch (IllegalExecutionStateException e) {
			return FutureUtils.completedExceptionally(e);
		}
	}
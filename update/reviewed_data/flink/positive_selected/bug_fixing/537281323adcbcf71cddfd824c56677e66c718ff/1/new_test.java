	public void testReleasingIdleSlotFailed() throws Exception {
		final ManualClock clock = new ManualClock();
		final SlotPool slotPool = new SlotPool(
			rpcService,
			jobId,
			clock,
			TestingUtils.infiniteTime(),
			timeout);

		try {
			final SlotPoolGateway slotPoolGateway = setupSlotPool(slotPool, resourceManagerGateway);

			final AllocationID expiredAllocationId = new AllocationID();
			final SlotOffer slotToExpire = new SlotOffer(expiredAllocationId, 0, ResourceProfile.UNKNOWN);

			final ArrayDeque<CompletableFuture<Acknowledge>> responseQueue = new ArrayDeque<>(2);
			taskManagerGateway.setFreeSlotFunction((AllocationID allocationId, Throwable cause) -> {
				if (responseQueue.isEmpty()) {
					return CompletableFuture.completedFuture(Acknowledge.get());
				} else {
					return responseQueue.pop();
				}
			});

			responseQueue.add(FutureUtils.completedExceptionally(new FlinkException("Test failure")));

			final CompletableFuture<Acknowledge> responseFuture = new CompletableFuture<>();
			responseQueue.add(responseFuture);

			assertThat(
				slotPoolGateway.registerTaskManager(taskManagerLocation.getResourceID()).get(),
				Matchers.is(Acknowledge.get()));

			assertThat(
				slotPoolGateway.offerSlot(taskManagerLocation, taskManagerGateway, slotToExpire).get(),
				Matchers.is(true));

			clock.advanceTime(timeout.toMilliseconds(), TimeUnit.MILLISECONDS);

			slotPool.triggerCheckIdleSlot();

			CompletableFuture<LogicalSlot> allocatedSlotFuture = slotPoolGateway.allocateSlot(
				new SlotRequestId(),
				new DummyScheduledUnit(),
				SlotProfile.noRequirements(),
				true,
				timeout);

			// wait until the slot has been fulfilled with the previously idling slot
			final LogicalSlot logicalSlot = allocatedSlotFuture.get();
			assertThat(logicalSlot.getAllocationId(), Matchers.is(expiredAllocationId));

			// return the slot
			slotPool.getSlotOwner().returnAllocatedSlot(logicalSlot).get();

			// advance the time so that the returned slot is now idling
			clock.advanceTime(timeout.toMilliseconds(), TimeUnit.MILLISECONDS);

			slotPool.triggerCheckIdleSlot();

			// request a new slot after the idling slot has been released
			allocatedSlotFuture = slotPoolGateway.allocateSlot(
				new SlotRequestId(),
				new DummyScheduledUnit(),
				SlotProfile.noRequirements(),
				true,
				timeout);

			// release the TaskExecutor before we get a response from the slot releasing
			slotPoolGateway.releaseTaskManager(taskManagerLocation.getResourceID(), null).get();

			// let the slot releasing fail --> since the owning TaskExecutor is no longer registered
			// the slot should be discarded
			responseFuture.completeExceptionally(new FlinkException("Second test exception"));

			try {
				// since the slot must have been discarded, we cannot fulfill the slot request
				allocatedSlotFuture.get(10L, TimeUnit.MILLISECONDS);
				fail("Expected to fail with a timeout.");
			} catch (TimeoutException ignored) {
				// expected
			}

		} finally {
			RpcUtils.terminateRpcEndpoint(slotPool, timeout);
		}
	}
	public void testReleaseSlots() {
		final JobID jid = new JobID();
		final SlotOwner owner = mock(SlotOwner.class);

		final SimpleSlot slot1 = new SimpleSlot(createAllocatedSlot(jid, 0), owner, 0);
		final SimpleSlot slot2 = new SimpleSlot(createAllocatedSlot(jid, 1), owner, 1);
		final SimpleSlot slot3 = new SimpleSlot(createAllocatedSlot(jid, 2), owner, 2);

		final FlinkCompletableFuture<SimpleSlot> incompleteFuture = new FlinkCompletableFuture<>();

		final FlinkCompletableFuture<SimpleSlot> completeFuture = new FlinkCompletableFuture<>();
		completeFuture.complete(slot2);

		final FlinkCompletableFuture<SimpleSlot> disposedSlotFuture = new FlinkCompletableFuture<>();
		slot3.releaseSlot();
		disposedSlotFuture.complete(slot3);

		// release all futures
		ExecutionGraphUtils.releaseSlotFuture(incompleteFuture);
		ExecutionGraphUtils.releaseSlotFuture(completeFuture);
		ExecutionGraphUtils.releaseSlotFuture(disposedSlotFuture);

		// only now complete the incomplete future
		incompleteFuture.complete(slot1);

		// verify that each slot was returned once to the owner
		verify(owner, times(1)).returnAllocatedSlot(eq(slot1));
		verify(owner, times(1)).returnAllocatedSlot(eq(slot2));
		verify(owner, times(1)).returnAllocatedSlot(eq(slot3));
	}
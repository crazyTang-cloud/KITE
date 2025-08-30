	public static void releaseSlotFuture(CompletableFuture<SimpleSlot> slotFuture) {
		slotFuture.handle(ReleaseSlotFunction.INSTANCE::apply);
	}
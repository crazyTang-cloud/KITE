	public static void releaseSlotFuture(Future<SimpleSlot> slotFuture) {
		slotFuture.handle(ReleaseSlotFunction.INSTANCE);
	}
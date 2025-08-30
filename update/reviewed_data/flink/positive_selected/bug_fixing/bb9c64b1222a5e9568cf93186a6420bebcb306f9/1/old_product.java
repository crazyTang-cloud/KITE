		public CompletableFuture<SimpleSlot> allocateSlot(
				ScheduledUnit task,
				boolean allowQueued,
				Collection<TaskManagerLocation> preferredLocations) {

			final SlotRequestID requestId = new SlotRequestID();
			CompletableFuture<SimpleSlot> slotFuture = gateway.allocateSlot(requestId, task, ResourceProfile.UNKNOWN, preferredLocations, timeout);
			slotFuture.whenComplete(
				(SimpleSlot slot, Throwable failure) -> {
					if (failure != null) {
						gateway.cancelSlotAllocation(requestId);
					}
			});
			return slotFuture;
		}
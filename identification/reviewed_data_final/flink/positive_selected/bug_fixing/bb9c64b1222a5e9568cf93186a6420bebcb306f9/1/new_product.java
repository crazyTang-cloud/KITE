		public CompletableFuture<LogicalSlot> allocateSlot(
				ScheduledUnit task,
				boolean allowQueued,
				Collection<TaskManagerLocation> preferredLocations) {

			final SlotRequestID requestId = new SlotRequestID();
			CompletableFuture<LogicalSlot> slotFuture = gateway.allocateSlot(requestId, task, ResourceProfile.UNKNOWN, preferredLocations, timeout);
			slotFuture.whenComplete(
				(LogicalSlot slot, Throwable failure) -> {
					if (failure != null) {
						gateway.cancelSlotAllocation(requestId);
					}
			});
			return slotFuture;
		}
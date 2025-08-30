		public boolean release(Throwable cause) {
			logicalSlotFuture.completeExceptionally(cause);

			boolean pendingLogicalSlotRelease = false;

			if (logicalSlotFuture.isDone() && !logicalSlotFuture.isCompletedExceptionally()) {
				// we have a single task slot which we first have to release
				final LogicalSlot logicalSlot = logicalSlotFuture.getNow(null);

				if ((logicalSlot != null) && (logicalSlot.isAlive())) {
					pendingLogicalSlotRelease = logicalSlot.releaseSlot(cause).isDone();
				}
			}

			if (!pendingLogicalSlotRelease) {
				parent.releaseChild(getGroupId());
			}

			return !pendingLogicalSlotRelease;
		}
	public void releaseSlot() {
		// cancel everything, if there is something. since this is atomically status based,
		// it will not happen twice if another attempt happened before or concurrently
		try {
			cancel();
		} finally {
			if (getParent() != null) {
				// we have to ask our parent to dispose us
				getParent().disposeChild(this);
			} else {
				// we have to give back the slot to the owning instance
				getInstance().returnAllocatedSlot(this);
			}
		}
	}
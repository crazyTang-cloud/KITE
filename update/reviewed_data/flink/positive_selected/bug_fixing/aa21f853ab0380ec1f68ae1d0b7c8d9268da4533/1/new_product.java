	public int unregister(SharedStateHandle state) {
		if (state == null) {
			return 0;
		}

		synchronized (registeredStates) {
			SharedStateRegistry.SharedStateEntry entry = registeredStates.get(state.getRegistrationKey());

			Preconditions.checkState(entry != null, "Cannot unregister a state that is not registered.");

			entry.decreaseReferenceCount();

			final int newReferenceCount = entry.getReferenceCount();

			// Remove the state from the registry when it's not referenced any more.
			if (newReferenceCount <= 0) {
				registeredStates.remove(state.getRegistrationKey());
				try {
					entry.getState().discardState();
				} catch (Exception e) {
					LOG.warn("Cannot properly discard the state {}.", entry.getState(), e);
				}
			}
			return newReferenceCount;
		}
	}
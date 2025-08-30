	public void unregister(SharedStateHandle state) {
		if (state == null) {
			return;
		}

		synchronized (registeredStates) {
			SharedStateEntry entry = registeredStates.get(state.getKey());

			if (entry == null) {
				throw new IllegalStateException("Cannot unregister an unexisted state.");
			}

			entry.decreaseReferenceCount();

			// Remove the state from the registry when it's not referenced any more.
			if (entry.getReferenceCount() == 0) {
				registeredStates.remove(state.getKey());

				try {
					entry.getState().discardState();
				} catch (Exception e) {
					LOG.warn("Cannot properly discard the state " + entry.getState() + ".", e);
				}
			}
		}
	}
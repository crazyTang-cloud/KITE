	public Map<InstanceID, Instance> getAllRegisteredInstances() {
		synchronized (this.lock) {
			// return a copy (rather than a Collections.unmodifiable(...) wrapper), such that
			// concurrent modifications do not interfere with the traversals or lookups
			return new HashMap<InstanceID, Instance>(this.registeredHostsById);
		}
	}
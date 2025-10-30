	public boolean isShutdown() {
		return reporters == null && executor.isShutdown();
	}
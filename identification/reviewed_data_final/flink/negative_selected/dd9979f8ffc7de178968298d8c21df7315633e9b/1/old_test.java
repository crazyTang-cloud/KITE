	public void afterTest() {
		this.ioManager.shutdown();
		assertTrue("IO Manager has not properly shut down.", ioManager.isProperlyShutDown());
	}
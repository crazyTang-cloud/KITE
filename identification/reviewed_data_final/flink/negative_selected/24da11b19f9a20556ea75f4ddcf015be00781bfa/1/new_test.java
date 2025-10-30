	public void shouldHaveNetworkTraffic() {

		try {
			final InternalInstanceProfilingData generateProfilingData = out.generateProfilingData(0L);
			assertEquals(0L, generateProfilingData.getReceivedBytes());
			assertEquals(0L, generateProfilingData.getTransmittedBytes());
		} catch (ProfilingException e) {
			fail(e.getMessage());
		}
	}
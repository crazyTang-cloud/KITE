	public void testRegistryNormal() {
		SharedStateRegistry sharedStateRegistry = new SharedStateRegistry();

		// register one state
		TestSharedState firstState = new TestSharedState("first");
		assertEquals(1, sharedStateRegistry.register(firstState));

		// register another state
		TestSharedState secondState = new TestSharedState("second");
		assertEquals(1, sharedStateRegistry.register(secondState));

		// register the first state again
		assertEquals(2, sharedStateRegistry.register(firstState));

		// unregister the second state
		assertEquals(0, sharedStateRegistry.unregister(secondState));

		// unregister the first state
		assertEquals(1, sharedStateRegistry.unregister(firstState));
	}
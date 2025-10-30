	public void testRegistryNormal() {
		SharedStateRegistry sharedStateRegistry = new SharedStateRegistry();

		// register one state
		TestSharedState firstState = new TestSharedState("first");
		sharedStateRegistry.register(firstState, true);
		assertEquals(1, sharedStateRegistry.getReferenceCount(firstState));

		// register another state
		TestSharedState secondState = new TestSharedState("second");
		sharedStateRegistry.register(secondState, true);
		assertEquals(1, sharedStateRegistry.getReferenceCount(secondState));

		// register the first state again
		sharedStateRegistry.register(firstState, false);
		assertEquals(2, sharedStateRegistry.getReferenceCount(firstState));

		// unregister the second state
		sharedStateRegistry.unregister(secondState);
		assertEquals(0, sharedStateRegistry.getReferenceCount(secondState));

		// unregister the first state
		sharedStateRegistry.unregister(firstState);
		assertEquals(1, sharedStateRegistry.getReferenceCount(firstState));
	}
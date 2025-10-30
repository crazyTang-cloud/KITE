	public static void assertTestRunFails(TestPlan testPlan) {
		boolean failed = false;
		try {
			testPlan.run();
		} catch (AssertionError error) {
			failed = true;
		}
		assertTrue("Test plan should have failed", failed);
	}
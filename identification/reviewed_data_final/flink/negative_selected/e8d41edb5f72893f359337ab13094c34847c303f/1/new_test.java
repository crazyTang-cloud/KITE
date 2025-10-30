	public void testTransitiveClosureWithIdAndPairMode() {
		final TransitiveClosure transitiveClosure = new TransitiveClosure(null);
		transitiveClosure.setClosureMode(ClosureMode.LINKS);
//		transitiveClosure.setIdProjection(new ObjectAccess("id"));
		final SopremoTestPlan sopremoTestPlan = new SopremoTestPlan(transitiveClosure);

		sopremoTestPlan.getInput(0).
			add(createPactJsonArray(createObjectNode("id", 11, "name", "a"), createObjectNode("id", 22, "name", "b"))).
			add(createPactJsonArray(createObjectNode("id", 11, "name", "a"), createObjectNode("id", 23, "name", "c"))).
			add(createPactJsonArray(createObjectNode("id", 14, "name", "e"), createObjectNode("id", 25, "name", "d"))).
			add(createPactJsonArray(createObjectNode("id", 16, "name", "a"), createObjectNode("id", 25, "name", "d")));

		sopremoTestPlan.getExpectedOutput(0).
			add(createPactJsonArray(createObjectNode("id", 11, "name", "a"), createObjectNode("id", 22, "name", "b"))).
			add(createPactJsonArray(createObjectNode("id", 11, "name", "a"), createObjectNode("id", 23, "name", "c"))).
			add(createPactJsonArray(createObjectNode("id", 22, "name", "b"), createObjectNode("id", 23, "name", "c"))).
			add(createPactJsonArray(createObjectNode("id", 14, "name", "e"), createObjectNode("id", 25, "name", "d"))).
			add(createPactJsonArray(createObjectNode("id", 16, "name", "a"), createObjectNode("id", 25, "name", "d"))).
			add(createPactJsonArray(createObjectNode("id", 14, "name", "e"), createObjectNode("id", 16, "name", "a")));
		sopremoTestPlan.run();
	}
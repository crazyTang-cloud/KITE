	public void settingValuesShouldWorkWithSourceContracts() {
		final CartesianProduct cartesianProduct = new CartesianProduct();
		final SopremoTestPlan testPlan = new SopremoTestPlan(cartesianProduct);
		testPlan.getInputForStream(cartesianProduct.getInput(0)).
			addValue("test1").
			addValue("test2");
		testPlan.getInputForStream(cartesianProduct.getInput(1)).
			addValue("test3").
			addValue("test4");
		testPlan.getExpectedOutputForStream(cartesianProduct.getOutput(0)).
			addArray("test1", "test3").
			addArray("test1", "test4").
			addArray("test2", "test3").
			addArray("test2", "test4");
		testPlan.run();
	}
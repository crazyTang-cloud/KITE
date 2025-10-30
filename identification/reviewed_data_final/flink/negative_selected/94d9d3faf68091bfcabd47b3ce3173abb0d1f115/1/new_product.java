	public void run() {
		final SopremoPlan sopremoPlan = new SopremoPlan();
		sopremoPlan.setContext(this.evaluationContext);
		sopremoPlan.setSinks(this.getOutputOperators(0, this.expectedOutputs.length));
		this.testPlan = new TestPlan(sopremoPlan.assemblePact());

		final Schema schema = sopremoPlan.getSchema();
		for (final Input input : this.inputs)
			input.prepare(this.testPlan, schema);
		for (final ExpectedOutput output : this.expectedOutputs)
			output.prepare(this.testPlan, schema);
		if (this.trace)
			SopremoUtil.trace();
		this.testPlan.run();
		if (this.trace)
			SopremoUtil.untrace();
		for (final ActualOutput output : this.actualOutputs)
			output.load(this.testPlan);
	}
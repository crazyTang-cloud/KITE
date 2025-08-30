	public void testRegularTaskExecution() {

		final Environment env = constructTestEnvironment();

		try {
			env.instantiateInvokable();
		} catch (Exception e) {
			fail(e.getMessage());
		}

		final TestExecutionListener executionListener = new TestExecutionListener(env, ExecutionScenario.REGULAR);
		env.registerExecutionListener(executionListener);
		env.startExecution();
		executionListener.waitForExecutionScenarioToComplete();
		env.unregisterExecutionListener(executionListener);

		checkInputOutputGates(env);
	}
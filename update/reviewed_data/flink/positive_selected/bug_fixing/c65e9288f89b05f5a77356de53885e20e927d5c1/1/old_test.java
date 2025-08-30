	public void testRegularTaskExecution() {

		final Environment env = constructTestEnvironment();

		env.instantiateInvokable();
		final TestExecutionListener executionListener = new TestExecutionListener(env, ExecutionScenario.REGULAR);
		env.registerExecutionListener(executionListener);
		env.startExecution();
		executionListener.waitForExecutionScenarioToComplete();
		env.unregisterExecutionListener(executionListener);

		checkInputOutputGates(env);
	}
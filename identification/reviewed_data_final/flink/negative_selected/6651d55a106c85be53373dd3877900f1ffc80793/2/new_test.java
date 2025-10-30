	private Environment constructTestEnvironment() {

		final Configuration runtimeConfig = new Configuration();
		final Environment env = new Environment(JOB_ID, TASK_NAME, SampleTask.class, runtimeConfig);

		env.setCurrentNumberOfSubtasks(2);
		env.setIndexInSubtaskGroup(0);

		return env;
	}
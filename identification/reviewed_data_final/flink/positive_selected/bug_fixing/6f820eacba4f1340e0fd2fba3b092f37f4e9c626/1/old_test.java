	public void testOperatorSpecificMaxParallelismRespected() {
		ExecutionEnvironment env = ExecutionEnvironment.getExecutionEnvironment();
		env.setParallelism(4);

		DataSource<Integer> input = env.fromElements(0);

		BootstrapTransformation<Integer> transformation = OperatorTransformation
			.bootstrapWith(input)
			.setMaxParallelism(1)
			.transform(new ExampleStateBootstrapFunction());

		int maxParallelism = transformation.getMaxParallelism(new SavepointMetadata(4, Collections.emptyList()));
		DataSet<TaggedOperatorSubtaskState> result = transformation.writeOperatorSubtaskStates(
			OperatorIDGenerator.fromUid("uid"),
			new MemoryStateBackend(),
			new Path(),
			maxParallelism
		);

		Assert.assertEquals("The parallelism of a data set should be constrained my the savepoint max parallelism", 1, getParallelism(result));
	}
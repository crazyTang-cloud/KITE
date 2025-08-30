	public void testSerialization() {

		final JobID jobID = new JobID();
		final ExecutionVertexID vertexID = new ExecutionVertexID();
		final String taskName = "task name";
		final int indexInSubtaskGroup = 0;
		final int currentNumberOfSubtasks = 1;
		final Configuration jobConfiguration = new Configuration();
		final Configuration taskConfiguration = new Configuration();
		final Class<? extends AbstractInvokable> invokableClass = RegularPactTask.class;
		final SerializableArrayList<GateDeploymentDescriptor> outputGates = new SerializableArrayList<GateDeploymentDescriptor>(
			0);
		final SerializableArrayList<GateDeploymentDescriptor> inputGates = new SerializableArrayList<GateDeploymentDescriptor>(
			0);

		final TaskDeploymentDescriptor orig = new TaskDeploymentDescriptor(jobID, vertexID, taskName,
			indexInSubtaskGroup, currentNumberOfSubtasks, jobConfiguration, taskConfiguration,
			invokableClass, outputGates, inputGates);

		TaskDeploymentDescriptor copy = null;

		try {
			LibraryCacheManager.register(jobID, new String[] {});
		} catch (IOException ioe) {
			fail(StringUtils.stringifyException(ioe));
		}

		try {
			copy = ServerTestUtils.createCopy(orig);
		} catch (IOException ioe) {
			fail(StringUtils.stringifyException(ioe));
		}

		assertFalse(orig.getJobID() == copy.getJobID());
		assertFalse(orig.getVertexID() == copy.getVertexID());
		assertFalse(orig.getTaskName() == copy.getTaskName());
		assertFalse(orig.getJobConfiguration() == copy.getJobConfiguration());
		assertFalse(orig.getTaskConfiguration() == copy.getTaskConfiguration());

		assertEquals(orig.getJobID(), copy.getJobID());
		assertEquals(orig.getVertexID(), copy.getVertexID());
		assertEquals(orig.getTaskName(), copy.getTaskName());
		assertEquals(orig.getIndexInSubtaskGroup(), copy.getIndexInSubtaskGroup());
		assertEquals(orig.getCurrentNumberOfSubtasks(), copy.getCurrentNumberOfSubtasks());
		assertEquals(orig.getNumberOfOutputGateDescriptors(), copy.getNumberOfOutputGateDescriptors());
		assertEquals(orig.getNumberOfInputGateDescriptors(), copy.getNumberOfInputGateDescriptors());

		try {
			LibraryCacheManager.register(jobID, new String[] {});
		} catch (IOException ioe) {
			fail(StringUtils.stringifyException(ioe));
		}
	}
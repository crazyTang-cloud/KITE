	public void testSerialization() {
		try {
			final JobID jobID = new JobID();
			final JobVertexID vertexID = new JobVertexID();
			final ExecutionAttemptID execId = new ExecutionAttemptID();
			final String taskName = "task name";
			final int indexInSubtaskGroup = 0;
			final int currentNumberOfSubtasks = 1;
			final Configuration jobConfiguration = new Configuration();
			final Configuration taskConfiguration = new Configuration();
			final Class<? extends AbstractInvokable> invokableClass = RegularPactTask.class;
			final List<GateDeploymentDescriptor> outputGates = new ArrayList<GateDeploymentDescriptor>(0);
			final List<GateDeploymentDescriptor> inputGates = new ArrayList<GateDeploymentDescriptor>(0);
	
			final TaskDeploymentDescriptor orig = new TaskDeploymentDescriptor(jobID, vertexID, execId, taskName,
				indexInSubtaskGroup, currentNumberOfSubtasks, jobConfiguration, taskConfiguration,
				invokableClass.getName(), outputGates, inputGates, new String[] { "jar1", "jar2" }, 47);
	
			final TaskDeploymentDescriptor copy = CommonTestUtils.createCopyWritable(orig);
	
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
			assertEquals(orig.getOutputGates(), copy.getOutputGates());
			assertEquals(orig.getInputGates(), copy.getInputGates());
		}
		catch (Exception e) {
			e.printStackTrace();
			fail(e.getMessage());
		}
	}